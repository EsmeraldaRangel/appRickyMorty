package com.example.rickandmorty.data

import androidx.room3.Database
import androidx.room3.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        CharacterEntity::class,
        UserCharCrossRef::class
    ],
    version = 1,
    exportSchema = false
)

abstract class Database : RoomDatabase() {
    abstract fun DAO() : DAO
}