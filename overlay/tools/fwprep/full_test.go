// SPDX-License-Identifier: GPL-3.0-or-later

package main

import (
	"errors"
	"os"
	"path/filepath"
	"strings"
	"testing"
	"time"
)

func TestWantedWhole(t *testing.T) {
	for name, want := range map[string]bool{
		"private/preboot/Cryptexes/OS/System/Library/Caches/com.apple.dyld/dyld_shared_cache_arm64e.07": true,
		"System/Library/Frameworks/Metal.framework/a.metallib":                                          true,
		"System/Library/PrivateFrameworks/HomeUI.framework/Assets.car":                                  false,
		"usr/standalone/update/ramdisk/arm64eSURamDisk.dmg":                                             false,
	} {
		if wantedWhole(name) != want {
			t.Errorf("%s: want %v", name, want)
		}
	}
}

// fetchFull goes in steps, tries a failed one again, leaves what is there alone, and stops when told.
func TestFetchFull(t *testing.T) {
	step, spare, retry := fullStep, fullSpare, fullRetry
	fullStep, fullSpare, fullRetry = 1<<20, 0, time.Millisecond
	defer func() { fullStep, fullSpare, fullRetry = step, spare, retry }()
	dir := t.TempDir()
	root := filepath.Join(dir, "root")
	os.MkdirAll(root, 0o755)
	for _, n := range []string{"a", "b"} {
		p := filepath.Join(root, n)
		os.WriteFile(p, nil, 0o644)
		os.Truncate(p, 3<<20)
	}
	f, _ := os.OpenFile(filepath.Join(root, "a"), os.O_RDWR, 0)
	f.WriteAt(make([]byte, 1<<20), 0)
	f.Close()
	s := &store{roots: []string{root}}
	pieces, total := s.missing([]string{"a", "b", "gone"}, nil)
	if total != 5<<20 || len(pieces) != 5 || pieces[0].off != 1<<20 {
		t.Fatalf("missing %v, %d", pieces, total)
	}
	state := func() string {
		b, _ := os.ReadFile(filepath.Join(dir, fullFile))
		return strings.TrimSpace(string(b))
	}
	calls := 0
	var got int64
	s.full.running = true
	s.fetchFull(pieces, total, func(p []profilePiece) error {
		if calls++; calls == 2 {
			return errors.New("offline")
		}
		for _, r := range p {
			got += r.n
		}
		return nil
	})
	if got != total || calls != 6 || state() != "5242880 5242880 done" || s.full.running {
		t.Errorf("got %d in %d calls: %s", got, calls, state())
	}
	s.full.running = true
	s.fetchFull(pieces, total, func(p []profilePiece) error { s.full.mu.Lock(); s.full.stop = true; s.full.mu.Unlock(); return nil })
	if state() != "1048576 5242880 stopped" {
		t.Errorf("stop: %s", state())
	}
	s.full.stop = false
	s.fetchFull(pieces, total, func(p []profilePiece) error { return errors.New("offline") })
	if state() != "0 5242880 error" {
		t.Errorf("offline: %s", state())
	}
	fullSpare = 1 << 62
	s.fetchFull(pieces, total, func(p []profilePiece) error { return nil })
	if state() != "0 5242880 space" {
		t.Errorf("space: %s", state())
	}
}
