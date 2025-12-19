package nl.astraeus.chat.version

import java.util.*

object Version {
  private val properties = Properties()

  init {
    javaClass.getResourceAsStream("/version.properties")?.use {
      properties.load(it)
    }
  }

  val group: String by lazy {
    properties.getProperty("group", "?")
  }
  val name: String by lazy {
    properties.getProperty("name", "?")
  }
  val version: String by lazy {
    properties.getProperty("version", "-.-.-")
  }
  val buildTime: String by lazy {
    properties.getProperty("buildTime", "?")
  }
}
