package com.mobile.salavip.ui.listener

import com.mobile.salavip.data.model.response.MovieDto

interface SearchItemListener {
    fun onClick(m: MovieDto){
        print("!!!")
    }

}