# Echo-Craft

**An open-source, client-side audio workspace for Minecraft 1.21.11 (Fabric).**

Echo-Craft is being built as a real in-game audio tool: import personal audio, manage playback, create sound cues, and eventually capture/share rhythm-based beat prints.

## Current implementation

- Fabric client mod entrypoint for Minecraft 1.21.11.
- Press **O** in-game to open the Echo-Craft workspace.
- Working Library, Soundboard, Beat Prints, and Settings navigation.
- WAV import through the system file picker.
- WAV playback, pause/resume, and stop controls.
- GitHub Actions build on Java 21.

## Planned development

- Persistent media library and playlists.
- MP3, OGG, FLAC, and audio extraction from MP4 (subject to decoder/library compatibility and licensing).
- Soundboard cue slots, per-cue volume, and mixer controls.
- Beat-print capture, JSON export/import, and configurable in-game cues.
- Automated tests and compatibility checks.

Unsupported formats are not advertised as working yet. The first playback implementation uses the Java Sound WAV support available in the runtime.

## Build

Requires Java 21 and Gradle 9.2.1 or a compatible Gradle installation.

```bash
gradle build
```

The distributable mod JAR is written to `build/libs/`.

## License

MIT. See [LICENSE](LICENSE).
