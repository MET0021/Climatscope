package com.myapp.climatscope.data.remote

import java.io.IOException

/** La clé OpenWeather n'est pas configurée dans local.properties. */
class MissingApiKeyException : IOException("OPENWEATHER_API_KEY is missing")

/** Réponse HTTP en erreur de l'API, avec son code pour pouvoir le traduire en message utilisateur. */
class HttpApiException(val code: Int, message: String) : IOException(message)
