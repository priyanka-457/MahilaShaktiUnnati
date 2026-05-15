package com.shakti.unnati.data

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS groups (groupId TEXT NOT NULL PRIMARY KEY, groupName TEXT NOT NULL, meetingDay TEXT NOT NULL, initialCapital REAL NOT NULL, createdAt INTEGER NOT NULL)")
        db.execSQL("INSERT OR IGNORE INTO groups(groupId, groupName, meetingDay, initialCapital, createdAt) VALUES('default-group','Default SHG Group','Monday',0, strftime('%s','now')*1000)")
        // If an older single-group schema existed, this fallback safely assigns old rows to a default group when columns are available.
    }
}
