package com.musicplayer;

import java.io.File;

/**
 * Represents a song in the playlist.
 * Contains file information and metadata.
 */
public class Song {

    private final File file;
    private String title;
    private String artist;
    private String album;
    private String duration;

    public Song(File file) {
        this.file = file;
        parseFileInfo();
    }

    /**
     * Parse basic info from filename.
     * Format expected: "Artist - Title.mp3" or just "Title.mp3"
     */
    private void parseFileInfo() {
        String fileName = file.getName();
        
        // Remove extension
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            fileName = fileName.substring(0, lastDot);
        }
        
        // Try to parse "Artist - Title" format
        if (fileName.contains(" - ")) {
            String[] parts = fileName.split(" - ", 2);
            this.artist = parts[0].trim();
            this.title = parts[1].trim();
        } else {
            this.title = fileName;
            this.artist = "Unknown Artist";
        }
        
        this.album = "Unknown Album";
        this.duration = "";
    }

    public File getFile() {
        return file;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getArtist() {
        return artist;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public String getAlbum() {
        return album;
    }

    public void setAlbum(String album) {
        this.album = album;
    }

    public String getDurationString() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getFilePath() {
        return file.getAbsolutePath();
    }

    @Override
    public String toString() {
        return title + " - " + artist;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Song song = (Song) obj;
        return file.equals(song.file);
    }

    @Override
    public int hashCode() {
        return file.hashCode();
    }
}
