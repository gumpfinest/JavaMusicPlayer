package com.musicplayer;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Main controller for the Music Player application.
 * Handles UI setup and media playback logic.
 */
public class MusicPlayerController {

    private final Stage stage;
    private final BorderPane root;
    
    // Media components
    private MediaPlayer mediaPlayer;
    private final ObservableList<Song> playlist;
    private int currentSongIndex = -1;
    
    // UI Components
    private ListView<Song> playlistView;
    private Label songTitleLabel;
    private Label artistLabel;
    private Label currentTimeLabel;
    private Label totalTimeLabel;
    private Slider progressSlider;
    private Slider volumeSlider;
    private Button playPauseButton;
    private Button shuffleButton;
    private Button repeatButton;
    
    // Playback state
    private boolean isPlaying = false;
    private boolean isShuffle = false;
    private RepeatMode repeatMode = RepeatMode.OFF;
    private boolean isUserChangingSlider = false;
    
    private enum RepeatMode {
        OFF, ONE, ALL
    }

    public MusicPlayerController(Stage stage) {
        this.stage = stage;
        this.playlist = FXCollections.observableArrayList();
        this.root = new BorderPane();
        
        setupUI();
    }

    private void setupUI() {
        root.getStyleClass().add("root-pane");
        
        // Top - Menu and controls
        root.setTop(createMenuBar());
        
        // Center - Playlist
        root.setCenter(createPlaylistArea());
        
        // Bottom - Player controls
        root.setBottom(createPlayerControls());
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        
        // File Menu
        Menu fileMenu = new Menu("File");
        
        MenuItem addFiles = new MenuItem("Add Files...");
        addFiles.setOnAction(e -> addFiles());
        
        MenuItem addFolder = new MenuItem("Add Folder...");
        addFolder.setOnAction(e -> addFolder());
        
        MenuItem clearPlaylist = new MenuItem("Clear Playlist");
        clearPlaylist.setOnAction(e -> clearPlaylist());
        
        SeparatorMenuItem separator = new SeparatorMenuItem();
        
        MenuItem exit = new MenuItem("Exit");
        exit.setOnAction(e -> {
            cleanup();
            Platform.exit();
        });
        
        fileMenu.getItems().addAll(addFiles, addFolder, clearPlaylist, separator, exit);
        
        // Playback Menu
        Menu playbackMenu = new Menu("Playback");
        
        MenuItem play = new MenuItem("Play/Pause");
        play.setOnAction(e -> togglePlayPause());
        
        MenuItem stop = new MenuItem("Stop");
        stop.setOnAction(e -> stopPlayback());
        
        MenuItem next = new MenuItem("Next");
        next.setOnAction(e -> playNext());
        
        MenuItem previous = new MenuItem("Previous");
        previous.setOnAction(e -> playPrevious());
        
        playbackMenu.getItems().addAll(play, stop, new SeparatorMenuItem(), next, previous);
        
        // Help Menu
        Menu helpMenu = new Menu("Help");
        
        MenuItem about = new MenuItem("About");
        about.setOnAction(e -> showAboutDialog());
        
        helpMenu.getItems().add(about);
        
        menuBar.getMenus().addAll(fileMenu, playbackMenu, helpMenu);
        
        return menuBar;
    }

    private VBox createPlaylistArea() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(10));
        container.getStyleClass().add("playlist-container");
        
        Label playlistLabel = new Label("Playlist");
        playlistLabel.getStyleClass().add("section-title");
        
        playlistView = new ListView<>(playlist);
        playlistView.getStyleClass().add("playlist-view");
        playlistView.setCellFactory(lv -> new SongListCell());
        playlistView.setPlaceholder(new Label("No songs added. Use File > Add Files to add music."));
        
        // Double-click to play
        playlistView.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                int index = playlistView.getSelectionModel().getSelectedIndex();
                if (index >= 0) {
                    playSongAtIndex(index);
                }
            }
        });
        
        VBox.setVgrow(playlistView, Priority.ALWAYS);
        
        container.getChildren().addAll(playlistLabel, playlistView);
        
        return container;
    }

    private VBox createPlayerControls() {
        VBox controlsContainer = new VBox(10);
        controlsContainer.setPadding(new Insets(15));
        controlsContainer.getStyleClass().add("player-controls");
        
        // Song info
        VBox songInfo = new VBox(5);
        songInfo.setAlignment(Pos.CENTER);
        
        songTitleLabel = new Label("No song playing");
        songTitleLabel.getStyleClass().add("song-title");
        
        artistLabel = new Label("");
        artistLabel.getStyleClass().add("artist-name");
        
        songInfo.getChildren().addAll(songTitleLabel, artistLabel);
        
        // Progress bar area
        HBox progressArea = new HBox(10);
        progressArea.setAlignment(Pos.CENTER);
        
        currentTimeLabel = new Label("0:00");
        currentTimeLabel.getStyleClass().add("time-label");
        
        progressSlider = new Slider(0, 100, 0);
        progressSlider.getStyleClass().add("progress-slider");
        HBox.setHgrow(progressSlider, Priority.ALWAYS);
        
        // Handle user interaction with progress slider
        progressSlider.setOnMousePressed(e -> isUserChangingSlider = true);
        progressSlider.setOnMouseReleased(e -> {
            if (mediaPlayer != null) {
                mediaPlayer.seek(Duration.seconds(progressSlider.getValue()));
            }
            isUserChangingSlider = false;
        });
        
        totalTimeLabel = new Label("0:00");
        totalTimeLabel.getStyleClass().add("time-label");
        
        progressArea.getChildren().addAll(currentTimeLabel, progressSlider, totalTimeLabel);
        
        // Main controls
        HBox mainControls = new HBox(15);
        mainControls.setAlignment(Pos.CENTER);
        
        shuffleButton = new Button("🔀");
        shuffleButton.getStyleClass().addAll("control-button", "small-button");
        shuffleButton.setOnAction(e -> toggleShuffle());
        
        Button prevButton = new Button("⏮");
        prevButton.getStyleClass().add("control-button");
        prevButton.setOnAction(e -> playPrevious());
        
        playPauseButton = new Button("▶");
        playPauseButton.getStyleClass().addAll("control-button", "play-button");
        playPauseButton.setOnAction(e -> togglePlayPause());
        
        Button nextButton = new Button("⏭");
        nextButton.getStyleClass().add("control-button");
        nextButton.setOnAction(e -> playNext());
        
        repeatButton = new Button("🔁");
        repeatButton.getStyleClass().addAll("control-button", "small-button");
        repeatButton.setOnAction(e -> toggleRepeat());
        
        mainControls.getChildren().addAll(shuffleButton, prevButton, playPauseButton, nextButton, repeatButton);
        
        // Volume control
        HBox volumeArea = new HBox(10);
        volumeArea.setAlignment(Pos.CENTER_RIGHT);
        
        Label volumeIcon = new Label("🔊");
        volumeIcon.getStyleClass().add("volume-icon");
        
        volumeSlider = new Slider(0, 1, 0.7);
        volumeSlider.getStyleClass().add("volume-slider");
        volumeSlider.setPrefWidth(100);
        volumeSlider.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(newVal.doubleValue());
            }
        });
        
        volumeArea.getChildren().addAll(volumeIcon, volumeSlider);
        
        // Layout
        HBox bottomRow = new HBox();
        bottomRow.setAlignment(Pos.CENTER);
        
        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);
        
        bottomRow.getChildren().addAll(leftSpacer, mainControls, rightSpacer, volumeArea);
        
        controlsContainer.getChildren().addAll(songInfo, progressArea, bottomRow);
        
        return controlsContainer;
    }

    private void addFiles() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Music Files");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Audio Files", "*.mp3", "*.wav", "*.m4a", "*.aac", "*.flac"),
            new FileChooser.ExtensionFilter("MP3 Files", "*.mp3"),
            new FileChooser.ExtensionFilter("WAV Files", "*.wav"),
            new FileChooser.ExtensionFilter("All Files", "*.*")
        );
        
        List<File> files = fileChooser.showOpenMultipleDialog(stage);
        if (files != null) {
            for (File file : files) {
                addSongToPlaylist(file);
            }
        }
    }

    private void addFolder() {
        javafx.stage.DirectoryChooser dirChooser = new javafx.stage.DirectoryChooser();
        dirChooser.setTitle("Select Music Folder");
        
        File directory = dirChooser.showDialog(stage);
        if (directory != null) {
            addFilesFromDirectory(directory);
        }
    }

    private void addFilesFromDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isFile() && isAudioFile(file)) {
                    addSongToPlaylist(file);
                } else if (file.isDirectory()) {
                    addFilesFromDirectory(file);
                }
            }
        }
    }

    private boolean isAudioFile(File file) {
        String name = file.getName().toLowerCase();
        return name.endsWith(".mp3") || name.endsWith(".wav") || 
               name.endsWith(".m4a") || name.endsWith(".aac") ||
               name.endsWith(".flac");
    }

    private void addSongToPlaylist(File file) {
        Song song = new Song(file);
        playlist.add(song);
    }

    private void clearPlaylist() {
        stopPlayback();
        playlist.clear();
        currentSongIndex = -1;
        updateSongInfo(null);
    }

    private void playSongAtIndex(int index) {
        if (index < 0 || index >= playlist.size()) {
            return;
        }
        
        // Stop current playback
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
        
        currentSongIndex = index;
        Song song = playlist.get(index);
        
        try {
            Media media = new Media(song.getFile().toURI().toString());
            mediaPlayer = new MediaPlayer(media);
            
            // Set volume
            mediaPlayer.setVolume(volumeSlider.getValue());
            
            // Update UI when ready
            mediaPlayer.setOnReady(() -> {
                Duration total = media.getDuration();
                progressSlider.setMax(total.toSeconds());
                totalTimeLabel.setText(formatTime(total));
                updateSongInfo(song);
            });
            
            // Update progress
            mediaPlayer.currentTimeProperty().addListener((obs, oldTime, newTime) -> {
                if (!isUserChangingSlider) {
                    progressSlider.setValue(newTime.toSeconds());
                    currentTimeLabel.setText(formatTime(newTime));
                }
            });
            
            // Handle end of media
            mediaPlayer.setOnEndOfMedia(() -> {
                handleSongEnd();
            });
            
            // Handle errors
            mediaPlayer.setOnError(() -> {
                showError("Playback Error", "Could not play: " + song.getTitle());
            });
            
            // Start playing
            mediaPlayer.play();
            isPlaying = true;
            playPauseButton.setText("⏸");
            
            // Select in playlist
            playlistView.getSelectionModel().select(index);
            playlistView.scrollTo(index);
            
        } catch (Exception e) {
            showError("Error", "Could not load file: " + e.getMessage());
        }
    }

    private void handleSongEnd() {
        switch (repeatMode) {
            case ONE:
                mediaPlayer.seek(Duration.ZERO);
                mediaPlayer.play();
                break;
            case ALL:
                playNext();
                break;
            case OFF:
            default:
                if (currentSongIndex < playlist.size() - 1) {
                    playNext();
                } else {
                    stopPlayback();
                }
                break;
        }
    }

    private void togglePlayPause() {
        if (mediaPlayer == null) {
            // Start playing first song if available
            if (!playlist.isEmpty()) {
                playSongAtIndex(0);
            }
            return;
        }
        
        if (isPlaying) {
            mediaPlayer.pause();
            playPauseButton.setText("▶");
            isPlaying = false;
        } else {
            mediaPlayer.play();
            playPauseButton.setText("⏸");
            isPlaying = true;
        }
    }

    private void stopPlayback() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
        isPlaying = false;
        playPauseButton.setText("▶");
        progressSlider.setValue(0);
        currentTimeLabel.setText("0:00");
        updateSongInfo(null);
    }

    private void playNext() {
        if (playlist.isEmpty()) return;
        
        int nextIndex;
        if (isShuffle) {
            nextIndex = (int) (Math.random() * playlist.size());
        } else {
            nextIndex = (currentSongIndex + 1) % playlist.size();
        }
        
        playSongAtIndex(nextIndex);
    }

    private void playPrevious() {
        if (playlist.isEmpty()) return;
        
        // If more than 3 seconds into song, restart it
        if (mediaPlayer != null && mediaPlayer.getCurrentTime().toSeconds() > 3) {
            mediaPlayer.seek(Duration.ZERO);
            return;
        }
        
        int prevIndex;
        if (isShuffle) {
            prevIndex = (int) (Math.random() * playlist.size());
        } else {
            prevIndex = currentSongIndex - 1;
            if (prevIndex < 0) {
                prevIndex = playlist.size() - 1;
            }
        }
        
        playSongAtIndex(prevIndex);
    }

    private void toggleShuffle() {
        isShuffle = !isShuffle;
        if (isShuffle) {
            shuffleButton.getStyleClass().add("active");
        } else {
            shuffleButton.getStyleClass().remove("active");
        }
    }

    private void toggleRepeat() {
        switch (repeatMode) {
            case OFF:
                repeatMode = RepeatMode.ALL;
                repeatButton.setText("🔁");
                repeatButton.getStyleClass().add("active");
                break;
            case ALL:
                repeatMode = RepeatMode.ONE;
                repeatButton.setText("🔂");
                break;
            case ONE:
                repeatMode = RepeatMode.OFF;
                repeatButton.setText("🔁");
                repeatButton.getStyleClass().remove("active");
                break;
        }
    }

    private void updateSongInfo(Song song) {
        if (song != null) {
            songTitleLabel.setText(song.getTitle());
            artistLabel.setText(song.getArtist());
        } else {
            songTitleLabel.setText("No song playing");
            artistLabel.setText("");
            totalTimeLabel.setText("0:00");
        }
    }

    private String formatTime(Duration duration) {
        int totalSeconds = (int) duration.toSeconds();
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%d:%02d", minutes, seconds);
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About Music Player");
        alert.setHeaderText("Music Player v1.0");
        alert.setContentText("A simple music player built with JavaFX.\n\n" +
                "Supports MP3, WAV, M4A, AAC, and FLAC formats.\n\n" +
                "© 2024 - Built with ❤️");
        alert.showAndWait();
    }

    public void cleanup() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
        }
    }

    public BorderPane getView() {
        return root;
    }

    /**
     * Custom ListCell for displaying songs in the playlist.
     */
    private class SongListCell extends ListCell<Song> {
        @Override
        protected void updateItem(Song song, boolean empty) {
            super.updateItem(song, empty);
            
            if (empty || song == null) {
                setText(null);
                setGraphic(null);
            } else {
                HBox container = new HBox(10);
                container.setAlignment(Pos.CENTER_LEFT);
                
                Label indexLabel = new Label(String.valueOf(getIndex() + 1));
                indexLabel.getStyleClass().add("song-index");
                indexLabel.setMinWidth(30);
                
                VBox songInfo = new VBox(2);
                Label titleLabel = new Label(song.getTitle());
                titleLabel.getStyleClass().add("cell-title");
                
                Label artistLabel = new Label(song.getArtist());
                artistLabel.getStyleClass().add("cell-artist");
                
                songInfo.getChildren().addAll(titleLabel, artistLabel);
                HBox.setHgrow(songInfo, Priority.ALWAYS);
                
                Label durationLabel = new Label(song.getDurationString());
                durationLabel.getStyleClass().add("cell-duration");
                
                container.getChildren().addAll(indexLabel, songInfo, durationLabel);
                
                setGraphic(container);
                setText(null);
                
                // Highlight currently playing song
                if (getIndex() == currentSongIndex) {
                    getStyleClass().add("playing");
                } else {
                    getStyleClass().remove("playing");
                }
            }
        }
    }
}
