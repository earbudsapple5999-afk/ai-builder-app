package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val ideaSummary: String,
    val type: String,
    val platform: String,
    val status: String,
    val designStyle: String,
    val techPreferencesJson: String,
    val additionalInstructions: String,
    val referenceImageUri: String?,
    val progressPercent: Int,
    val isArchived: Boolean,
    val updatedAtMillis: Long,
    val createdAtMillis: Long,
    val planJson: String,
    val moduleCount: Int,
    val fileCount: Int,
    val websiteSeoTitle: String,
    val websitePrimaryColor: String,
    val buildStatusLabel: String,
    val testStatusLabel: String
)

@Entity(tableName = "project_files")
data class ProjectFileEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val path: String,
    val language: String,
    val content: String,
    val lastModifiedMillis: Long,
    val versionNumber: Int
)

@Entity(tableName = "file_versions")
data class FileVersionEntity(
    @PrimaryKey val id: String,
    val fileId: String,
    val label: String,
    val content: String,
    val timestampMillis: Long
)

@Entity(tableName = "project_memories")
data class ProjectMemoryEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val category: String,
    val title: String,
    val content: String,
    val updatedAtMillis: Long,
    val sourceLabel: String
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val projectId: String?,
    val title: String,
    val updatedAtMillis: Long
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val isUser: Boolean,
    val text: String,
    val timestampMillis: Long,
    val modeBadge: String?
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val title: String,
    val message: String,
    val timestampMillis: Long,
    val isRead: Boolean,
    val relatedProjectId: String?
)

@Entity(tableName = "activity_events")
data class ActivityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val subtitle: String,
    val timestampMillis: Long,
    val category: String
)
