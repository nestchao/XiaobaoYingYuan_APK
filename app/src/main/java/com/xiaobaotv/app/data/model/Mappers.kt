package com.xiaobaotv.app.data.model

import com.xiaobaotv.app.data.remote.SITE_BASE_URL
import com.xiaobaotv.app.domain.model.VodContent

fun VodItem.toDomain(): VodContent {
    return VodContent(
        id = vodId,
        name = vodName,
        pic = if (vodPic.startsWith("http")) vodPic else "$SITE_BASE_URL$vodPic",
        actor = vodActor,
        director = vodDirector,
        area = vodArea,
        year = vodYear,
        content = vodContent,
        remarks = vodRemarks,
        score = vodScore,
        typeId = type?.typeId ?: 0,
        typeName = type?.typeName
    )
}
