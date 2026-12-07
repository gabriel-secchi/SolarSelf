package com.gma.data_local.dbModel

import io.realm.kotlin.types.RealmObject

class DbConfigApiModel : RealmObject {
    var keyId: String = ""
    var apiUrl: String = ""
    var keySecret: String = ""
}
