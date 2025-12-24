# Music Player

A modern, feature-rich music player application built with JavaFX.

![Java](https://img.shields.io/badge/Java-17+-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![License](https://img.shields.io/badge/License-MIT-green)

## Features

- **Audio Playback** - Supports MP3, WAV, M4A, AAC, and FLAC formats
- **Playlist Management** - Add files, folders, and manage your playlist
- **Shuffle Mode** - Randomize your playback order
- **Repeat Modes** - Repeat all, repeat one, or no repeat
- **Volume Control** - Adjustable volume slider
- **Progress Tracking** - See current position and total duration
- **Modern Dark UI** - Beautiful dark theme design

## Requirements

- Java 17 or higher
- Maven 3.6 or higher

## Getting Started

### Clone and Build

```bash
# Navigate to the project directory
cd MusicPlayer

# Build the project
mvn clean install

# Run the application
mvn javafx:run
```

### Using the Application

1. **Add Music Files**
   - Go to `File > Add Files...` to select individual music files
   - Go to `File > Add Folder...` to add all music from a folder (including subfolders)

2. **Playback Controls**
   - Click the **Play/Pause** button to start or pause playback
   - Use **Previous** and **Next** to navigate between songs
   - Double-click any song in the playlist to play it

3. **Shuffle and Repeat**
   - Click the shuffle button to toggle shuffle mode
   - Click the repeat button to cycle through repeat modes (Off -> All -> One)

4. **Volume and Progress**
   - Drag the progress slider to seek within the current song
   - Adjust the volume using the volume slider on the right

## Project Structure

```
MusicPlayer/
├── pom.xml                          # Maven configuration
├── README.md                        # This file
└── src/
    └── main/
        ├── java/
        │   └── com/musicplayer/
        │       ├── MusicPlayerApp.java       # Main application entry point
        │       ├── MusicPlayerController.java # UI and playback logic
        │       └── Song.java                  # Song data model
        └── resources/
            └── styles/
                └── style.css                  # Application styling
```

## Building a Standalone Executable

To create a native Windows executable:

```bash
# First, create a fat JAR
mvn clean package

# Then use jpackage (requires JDK 14+)
jpackage --input target/ \
         --name MusicPlayer \
         --main-jar music-player-1.0.0.jar \
         --main-class com.musicplayer.MusicPlayerApp \
         --type exe \
         --win-shortcut \
         --win-menu
```

## Keyboard Shortcuts

| Action | Shortcut |
|--------|----------|
| Play/Pause | Space (when focused) |
| Add Files | File Menu |
| Exit | Alt+F4 |

## Supported Audio Formats

| Format | Extension | Support |
|--------|-----------|---------|
| MP3 | .mp3 | Full |
| WAV | .wav | Full |
| M4A | .m4a | Full |
| AAC | .aac | Full |
| FLAC | .flac | Requires codec |

## Customization

### Changing the Theme

Edit `src/main/resources/styles/style.css` to customize the appearance. Key color variables:

- `#1a1a2e` - Main background
- `#16213e` - Secondary background
- `#0f3460` - Accent background
- `#e94560` - Primary accent (buttons, highlights)
- `#ffffff` - Primary text
- `#aaaaaa` - Secondary text

## Troubleshooting

### "No song playing" after adding files
- Ensure the audio files are in a supported format
- Check that the files are not corrupted

### Audio doesn't play
- Verify Java and JavaFX are properly installed
- Some formats may require additional system codecs

### Application won't start
- Make sure you have Java 17+ installed: `java -version`
- Ensure Maven is installed: `mvn -version`

## License

This project is open source and available under the MIT License.

## Contributing

Contributions are welcome! Feel free to submit issues and pull requests.

---

Built with JavaFX
