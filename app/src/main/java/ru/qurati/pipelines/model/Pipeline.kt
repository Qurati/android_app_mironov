package ru.qurati.pipelines.model

data class Pipeline(
    var id: Int = 0,
    var name: String = "",
    var length: Double = 0.0,
    var diameter: Int = 0,
    var pressure: Double = 0.0,
    var status: String = "Active"
)