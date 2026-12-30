// SPDX-License-Identifier: GPL-3.0-or-later

package main

import (
	"fmt"
	"os"
	"path/filepath"
	"strings"
	"sync"
	"syscall"
	"time"

	"golang.org/x/sys/unix"
)

// All the code of iOS ahead of its use. An app stops for each part of iOS it is the first to use,
// until that is downloaded: most of these parts are in the dyld cache, the rest mostly in the
// folders of fullDirs. "full start" has the store fetch all of it, for whom has the space.
//
//	full size    says how much is missing
//	full start   fetches it, in steps, until there or stopped; goes on where an earlier run ended
//	full stop    ends it after the step it is at
//
// Its state goes to store.full beside the root, as one line: DONE TOTAL STATE, in bytes of the
// root. STATE is idle, running, stopped, done, space (the phone has too little) or error.

const fullFile = "store.full"

// fullDirs are the folders whose files are wanted whole beside the dyld cache.
var fullDirs = []string{"System/Library/Frameworks/", "System/Library/Fonts/", "System/Library/CoreImage/"}

// Variables for the test.
var (
	fullStep  int64 = 128 << 20       // iOS's profiles get their turn between two steps
	fullSpare int64 = 1 << 30         // left free on the phone
	fullRetry       = 5 * time.Second // after a step that failed
	fullTries       = 6               // of one step
)

type fullState struct {
	mu            sync.Mutex
	running, stop bool
}

func wantedWhole(name string) bool {
	if isCacheFile(name) {
		return true
	}
	for _, d := range fullDirs {
		if strings.HasPrefix(name, d) {
			return true
		}
	}
	return false
}

// missing are the holes of the files names (paths in the root), and their bytes.
func (s *store) missing(names []string, size func(string) int64) (out []profilePiece, total int64) {
	add := func(name string, off, end int64) {
		for ; off < end; off += fullStep {
			n := min(fullStep, end-off)
			out = append(out, profilePiece{name, off, n})
			total += n
		}
	}
	for _, p := range names {
		name := "root/" + p
		f, err := os.Open(s.path(name))
		if err != nil {
			if os.IsNotExist(err) && s.names != nil {
				add(name, 0, size(p)) // not made yet: fill makes it
			}
			continue
		}
		if st, err := f.Stat(); err == nil && st.Mode().IsRegular() {
			for _, h := range holes(int(f.Fd()), 0, st.Size()) {
				add(name, h[0], h[1])
			}
		}
		f.Close()
	}
	return out, total
}

func (s *store) sayFull(done, total int64, state string) {
	p := filepath.Join(filepath.Dir(s.roots[0]), fullFile)
	if err := os.WriteFile(p+".tmp", []byte(fmt.Sprintf("%d %d %s\n", done, total, state)), 0o644); err == nil {
		os.Rename(p+".tmp", p)
	}
}

func (s *store) fullRequest(what string) error {
	if s.ipsw == nil {
		return syscall.ENOTSUP
	}
	s.full.mu.Lock()
	defer s.full.mu.Unlock()
	switch what {
	case "stop":
		s.full.stop = true
		return nil
	case "size", "start":
		if s.full.running {
			if what == "start" {
				s.full.stop = false
			}
			return nil
		}
	default:
		return syscall.EINVAL
	}
	var names []string
	for _, n := range s.ipsw.ix.names {
		if wantedWhole(n) {
			names = append(names, n)
		}
	}
	pieces, total := s.missing(names, func(p string) int64 { return s.ipsw.ix.files[p].size })
	if what == "size" {
		state := "idle"
		if total == 0 {
			state = "done"
		}
		s.sayFull(0, total, state)
		return nil
	}
	s.full.running, s.full.stop = true, false
	s.sayFull(0, total, "running")
	go s.fetchFull(pieces, total, s.fetchIPSW)
	return nil
}

func (s *store) fetchFull(pieces []profilePiece, total int64, fetch func([]profilePiece) error) {
	var done int64
	end := func(state string) {
		s.full.mu.Lock()
		defer s.full.mu.Unlock()
		s.full.running = false
		s.sayFull(done, total, state)
		fmt.Printf("store: full: %s, %d of %d MB\n", state, done>>20, total>>20)
	}
	for tries := 0; len(pieces) > 0; {
		s.full.mu.Lock()
		stop := s.full.stop
		s.full.mu.Unlock()
		if stop {
			end("stopped")
			return
		}
		k, step := 0, int64(0)
		for k < len(pieces) && (k == 0 || step+pieces[k].n <= fullStep) {
			step += pieces[k].n
			k++
		}
		var fs unix.Statfs_t
		if err := unix.Statfs(s.roots[0], &fs); err == nil && int64(fs.Bavail)*int64(fs.Bsize) < step+fullSpare {
			end("space")
			return
		}
		err := func() error {
			s.prefetchMu.Lock()
			defer s.prefetchMu.Unlock()
			s.extra.Store(true)
			defer s.extra.Store(false)
			return fetch(pieces[:k])
		}()
		if err != nil {
			if tries++; tries >= fullTries {
				end("error")
				return
			}
			time.Sleep(fullRetry)
			continue
		}
		tries = 0
		done += step
		pieces = pieces[k:]
		s.sayFull(done, total, "running")
	}
	end("done")
}
