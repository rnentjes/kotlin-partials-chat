package nl.astraeus.chat.page

import kotlinx.html.head
import kotlinx.html.id
import kotlinx.html.link
import kotlinx.html.title
import nl.astraeus.chat.ChatSession
import nl.astraeus.chat.version.Version
import nl.astraeus.partials.web.Builder
import nl.astraeus.partials.web.PartialsPage
import java.io.Serializable

abstract class HeadPage<T : Serializable>(
  initialData: () -> T
) : PartialsPage<ChatSession, T>(initialData) {
  open var pageTitle: String = "Chat v.${Version.version}"

  override fun Builder.headContent() {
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

