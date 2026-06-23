package ru.qurati.pipelines.model

data class Section(
    var id: Int = 0,
    var pipelineId: Int = 0,
    var startPoint: String = "",
    var endPoint: String = "",
    var coatingType: String = "",
    var lastInspectionDate: String = ""
)