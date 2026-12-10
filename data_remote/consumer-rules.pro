# Gson uses these field names as the API's JSON keys, including nested responses.
-keepattributes Signature
-keep,allowobfuscation class com.gma.data_remote.models.Station*
-keepclassmembers class com.gma.data_remote.models.Station* {
    !static !transient <fields>;
}
-keepclassmembers class com.gma.data_remote.requestModel.* {
    !static !transient <fields>;
}

# Monthly and period queries serialize this parameter object directly with Gson.
-keepclassmembers class com.gma.data_remote.dataSource.StationMonthDataSource$ParamsToList {
    !static !transient <fields>;
}

# Retrofit 2.9 inspects suspend return types through Continuation<Response<T>>.
# Full-mode R8 needs explicit matches to retain their generic signatures.
-keep,allowoptimization,allowshrinking,allowobfuscation class kotlin.coroutines.Continuation
-keep,allowoptimization,allowshrinking,allowobfuscation class retrofit2.Response

# OkHttp detects these optional JVM TLS providers before using them.
-dontwarn org.bouncycastle.jsse.BCSSLParameters
-dontwarn org.bouncycastle.jsse.BCSSLSocket
-dontwarn org.bouncycastle.jsse.provider.BouncyCastleJsseProvider
-dontwarn org.conscrypt.Conscrypt$Version
-dontwarn org.conscrypt.Conscrypt
-dontwarn org.conscrypt.ConscryptHostnameVerifier
-dontwarn org.openjsse.javax.net.ssl.SSLParameters
-dontwarn org.openjsse.javax.net.ssl.SSLSocket
-dontwarn org.openjsse.net.ssl.OpenJSSE