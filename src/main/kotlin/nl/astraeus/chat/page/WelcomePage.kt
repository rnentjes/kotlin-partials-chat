package nl.astraeus.chat.page

import io.undertow.server.HttpServerExchange
import kotlinx.html.ButtonType
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import nl.astraeus.partials.web.Builder
import nl.astraeus.partials.web.NoData
import nl.astraeus.partials.web.onClick
import nl.astraeus.partials.web.onSubmit
import nl.astraeus.partials.web.partial

class WelcomePage : HeadPage<NoData>({ NoData() }) {
  var errorMessage: String? = null

  override fun process(): String? {
    var result: String? = null

    request.value("action") { value ->
      when(value) {
        "enter-chat" -> {
          val name = request.get("name")

          if (name.isNullOrBlank()) {
            errorMessage = "Please enter a name"

            update(warnings)
          } else {
            session.name = name

            result = "/chat"
          }
        }
      }
    }

    return result
  }

  override fun Builder.content(exchange: HttpServerExchange) {
    div("container") {
      + "Who is entering the chat?"

      label {
        htmlFor = "name"
        + "Name:"
      }
      input {
        id = "name"
        name = "name"
        value = session.name

        attributes["onkeydown"] = "if (event.keyCode == 13) { event.preventDefault(); this.nextElementSibling.click(); }"
        onSubmit("action" to "enter-chat")
      }
      button {
        type = ButtonType.button
        onClick("action" to "enter-chat")

        + "Enter chat"
      }
      partial(warnings)
    }
  }

  val warnings by partial { _, _ ->
    div("warnings") {
      errorMessage?.let {
        +it
      }
    }
  }
}
