package nl.astraeus.chat.page

import kotlinx.html.*
import nl.astraeus.chat.ChatSession
import nl.astraeus.chat.version.Version
import nl.astraeus.partials.web.PartialsPage
import nl.astraeus.partials.web.Request
import java.io.Serializable
import kotlin.time.ExperimentalTime

abstract class HeadPage<T : Serializable>(
  request: Request,
  session: ChatSession,
  data: T,
) : PartialsPage<ChatSession, T>(
  request,
  session,
  data,
) {
  open var pageTitle: String = "Chat v.${Version.version}"

  override fun HTML.head() {
    head {
      id = "page-head"
      title {
        id = "page-title"

        +pageTitle
      }
      // resourceUrlPrefix parameter is default /static so that's where we can find the resources we added
      link {
        rel = "stylesheet"
        href = "/static/pico.indigo.min.css"
      }
      link {
        rel = "stylesheet"
        href = "/static/chat.css"
      }
    }
  }
}

