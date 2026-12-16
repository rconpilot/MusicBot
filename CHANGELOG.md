# Changelog

All notable changes to MusicBot will be documented in this file.

## [1.2.0] — 2026-12-16

The Revival Update. MusicBot is verified again on current
Minecraft and Simple Voice Chat releases, and a round of
playback bugs found in a full code audit is fixed.

### Fixed

- **Queued songs could be skipped:** the end-of-track signal
  fires every 20 ms, and several queued "advance" calls could
  each poll the queue — silently skipping a song. Advancing
  is now guarded so it happens exactly once per track.
- **Duplicate group monitors:** every track spawned a new
  membership-monitor thread, and earlier monitors kept
  running alongside it. A session now has exactly one.
- **Playback could loop one frame forever:** the shared
  frame clock was driven only by the DJ's audio player; if
  that player was missing, nobody advanced the clock. Any
  member with a live player now drives the clock as a
  fallback.
- **ffmpeg conversion timeout never fired:** ffmpeg output
  was drained inline, blocking until the process exited on
  its own. Output is now drained on a separate thread and
  the 120 s timeout is real.
- **Truncated audio could poison the cache:** a failed or
  timed-out conversion could leave a partial `.pcm` that
  later plays mistook for a valid cache entry. Conversions
  now write to a temp file and are moved into the cache
  only on success.
- **Paused BossBar lost its PAUSED title:** the per-second
  progress refresh overwrote the paused title with the
  playing format. The display now tracks the paused state.
- **Linux servers disabled the plugin with the default
  config:** the old default `ffmpeg-path` pointed at a
  Windows `.exe`. The default is now `ffmpeg` (system
  PATH), and if a configured path does not run, MusicBot
  falls back to a system ffmpeg instead of disabling
  itself. `/music reload` re-checks ffmpeg, so fixing the
  path no longer needs a server restart.
- **DJ disconnects clean up immediately:** quitting the
  server now ends the DJ's session right away and drops
  stale per-player state, instead of waiting for the next
  membership check.
- Assorted hardening: scheduling after plugin disable no
  longer throws, `max-queue-size` below 1 is clamped, and
  the ffmpeg startup check has a timeout.

### Changed

- Built against Spigot API 1.21.8 and voicechat-api 2.6.27;
  verified live on Paper 1.21.11 with Simple Voice Chat
  2.6.x. Still runs on Spigot/Paper 1.20.2+ with Simple
  Voice Chat 2.5.x+.
- README installation steps rewritten (the FFmpeg step was
  garbled), demo image alt text corrected, requirements
  and the `/m` alias documented.

## [1.1.0] — 2026-11-09

The Group Session Update. One Voice Chat group now has exactly one shared
music session, and the README's v1.1.0 notes now match the code.

### Fixed

- **Shared group session enforced:** `/music play` from any group member now
  queues into the group's active session instead of starting a parallel one,
  so two members can no longer play different songs over each other.
- **DJ-only controls:** stop, pause, resume, skip and volume changes are now
  explicitly DJ-only — other members get an "Only the DJ can control
  playback!" message instead of a misleading "Nothing is playing!".
- **Queue visibility:** `/music queue` shows the group's shared queue even
  when the caller has no session of their own; `/music volume` without
  arguments shows the session volume.
- **Stale audio cache:** the PCM cache key now includes the file's
  modification time and size, so replacing a music file with the same name
  no longer plays the old cached audio.

### Added

- Group-based sessions: each Voice Chat group has exactly one shared music
  session.
- DJ system: the player who starts the music becomes the DJ; only the DJ
  controls playback.
- BossBar now-playing display with progress, visible to group members.
- Smart song search: exact, filename, contains (scored) and word matching.
- Tab completion for song names.
- Session volume control.
- Custom Voice Chat volume category with icon.

### Security

- Path traversal protection (blocks `../../` attacks) and input sanitization
  on all commands.
- No system paths exposed to players; error messages sanitized.
- File access restricted to `plugins/MusicBot/`.
- 1-second command cooldown (rate limiting).

### Notes

- Group membership is checked every 3 seconds; when the DJ leaves the group,
  music stops automatically.
- Multi-language support (`/music lang`) is not part of this release — the
  README previously listed it by mistake.

## [1.0.0] — 2026-06-27

- Initial release: Spigot/Paper plugin that plays music through Simple Voice
  Chat groups — queue, skip, per-player volume, BossBar now-playing.
