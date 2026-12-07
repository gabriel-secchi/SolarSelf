package com.gma.data_local.implementationDao

import com.gma.data_local.dbModel.DbConfigApiModel
import com.gma.data_local.dao.ConfigApiDao
import com.gma.data_local.model.DataAccess
import io.realm.kotlin.Realm

class ConfigApiDaoImpl(
    database: Realm
) : ConfigApiDao, CustomDaoImpl<DbConfigApiModel>(database, DbConfigApiModel::class) {

    override fun saveDataAccess(dataAccess: DataAccess) {
        add(
            DbConfigApiModel().apply {
                apiUrl = dataAccess.apiUrl
                keyId = dataAccess.keyId
                keySecret = dataAccess.keySecret
            }
        )
    }

    override fun getDataAccess(): DataAccess? {
        val data = findFirst()
        return data?.let {
            DataAccess(
                apiUrl = it.apiUrl,
                keyId = it.keyId,
                keySecret = it.keySecret,
            )
        }
    }

    override fun removeDataAccess() : Boolean {
        try {
            val data = findFirst()
            data?.let {
                delete(it)
            }
            return true
        }
        catch (ex: Exception) {
            return false
        }

    }
}