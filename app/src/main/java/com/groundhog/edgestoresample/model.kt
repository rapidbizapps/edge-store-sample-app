package com.groundhog.edgestoresample

import com.groundhog.edgestore.EdgeEntity
import com.groundhog.edgestore.Indexed
import kotlinx.serialization.Serializable

@Serializable
data class Task(
    override var id: String = "",
    @Indexed override var remoteId: String? = null,
    var name: String = ""
) : EdgeEntity

@Serializable
data class TaskProgress(
    override var id: String = "",
    @Indexed override var remoteId: String? = null,
    val taskId: String,
    val note: String
) : EdgeEntity
