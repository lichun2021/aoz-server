package com.camelgames.storage;

public enum EntryStatus {
    fresh, // a new entry
    db, // an entry from db, but not cache
    cache, // an entry from cache
    redis, // an entry from redis
    updated, // an updated entry
    deleted // a deleted entry
};