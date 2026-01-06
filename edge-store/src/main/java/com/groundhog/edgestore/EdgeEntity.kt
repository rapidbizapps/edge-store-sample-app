package com.groundhog.edgestore

/**
 * Represents a record that EdgeStore can persist.
 */
interface EdgeEntity {
    var id: String
    var remoteId: String?
}

/**
 * Marker annotation to note indexed fields when backing ObjectBox models exist.
 */
@Target(AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class Indexed
