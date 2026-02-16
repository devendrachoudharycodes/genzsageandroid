package com.genzsage.genzsage.domain.model


class RegisterSageState (
    val identity:String="",
    val email:String="",
    val phoneNumber:String="",
    val country:String="",
    val password:String="",
    val confirmPassword:String="",
    val profileName:String="",
    val birthdate:String="",
    val bio:String="",
    val private:Boolean=false
)