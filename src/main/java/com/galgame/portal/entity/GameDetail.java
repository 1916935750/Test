package com.galgame.portal.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDate;
import java.time.LocalDateTime;

@TableName("game_details")
public class GameDetail {

    @TableId
    private Long id;
    private Long gameId;
    private String storyIntro;
    private String routeIntro;
    private String characterIntro;
    private String systemRequirement;
    private String developer;
    private LocalDate releaseDate;
    private String language;
    private String fileSize;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getGameId() {
        return gameId;
    }

    public void setGameId(Long gameId) {
        this.gameId = gameId;
    }

    public String getStoryIntro() {
        return storyIntro;
    }

    public void setStoryIntro(String storyIntro) {
        this.storyIntro = storyIntro;
    }

    public String getRouteIntro() {
        return routeIntro;
    }

    public void setRouteIntro(String routeIntro) {
        this.routeIntro = routeIntro;
    }

    public String getCharacterIntro() {
        return characterIntro;
    }

    public void setCharacterIntro(String characterIntro) {
        this.characterIntro = characterIntro;
    }

    public String getSystemRequirement() {
        return systemRequirement;
    }

    public void setSystemRequirement(String systemRequirement) {
        this.systemRequirement = systemRequirement;
    }

    public String getDeveloper() {
        return developer;
    }

    public void setDeveloper(String developer) {
        this.developer = developer;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public void setReleaseDate(LocalDate releaseDate) {
        this.releaseDate = releaseDate;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getFileSize() {
        return fileSize;
    }

    public void setFileSize(String fileSize) {
        this.fileSize = fileSize;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
