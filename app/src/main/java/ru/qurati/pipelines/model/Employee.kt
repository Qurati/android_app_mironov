package ru.qurati.pipelines.model

data class Employee(
    var id: Int = 0,
    var fullName: String = "",
    var position: String = "",
    var phone: String = "",
    var login: String = "",
    var password: String = ""
)