package com.example.zd7_v9

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val UNIVERSITY_LIST = "university_list"
    const val MANAGEMENT = "management"
    const val PROFILE = "profile"

    // Маршруты с параметрами
    const val UNIVERSITY_DETAIL = "university_detail/{universityId}"
    fun universityDetail(id: Long) = "university_detail/$id"

    const val SPECIALTY_DETAIL = "specialty_detail/{specialtyId}"
    fun specialtyDetail(id: Long) = "specialty_detail/$id"
}