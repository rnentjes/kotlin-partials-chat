package nl.astraeus.chat.page

import io.undertow.server.HttpServerExchange
import kotlinx.html.ButtonType
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import nl.astraeus.chat.ChatSession
import nl.astraeus.partials.web.Builder
import nl.astraeus.partials.web.NoData
import nl.astraeus.partials.web.Request
import nl.astraeus.partials.web.onClick
import nl.astraeus.partials.web.onSubmit

class WelcomePage(
  request: Request,
  session: ChatSession,
  // We don't need any data for this page
  data: NoData,
) : HeadPage<NoData>(
  request,
  session,
  data,
) {
  var errorMessage: String? = null

  override fun process(): String? {
    var result: String? = null

    request.value("action") { value ->
      when(value) {
        "enter-chat" -> {
          val name = request.get("name")

          if (name.isNullOrBlank()) {
            errorMessage = "Please enter a name"

            refresh("warnings")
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
      div("warnings") {
        id = "warnings"
        errorMessage?.let {
          +it
        }
      }
    }
  }

}
