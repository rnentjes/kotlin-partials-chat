package nl.astraeus.chat.page

import io.undertow.server.HttpServerExchange
import kotlinx.html.ButtonType
import kotlinx.html.InputType
import kotlinx.html.button
import kotlinx.html.div
import kotlinx.html.h1
import kotlinx.html.hr
import kotlinx.html.id
import kotlinx.html.input
import kotlinx.html.label
import nl.astraeus.partials.web.Builder
import nl.astraeus.partials.web.NoData
import nl.astraeus.partials.web.PartialsConnections
import nl.astraeus.partials.web.onClick
import nl.astraeus.partials.web.onSubmit
import nl.astraeus.partials.web.partial
import java.util.concurrent.ConcurrentLinkedQueue

const val CHAT_LINES = 25
val chatLines = ConcurrentLinkedQueue<String>()

class ChatPage : HeadPage<NoData>({ NoData() }) {

  override fun process(): String? {
    if (session.name.isBlank()) {
      return "/welcome"
    }

    request.value("action") { value ->
      if (value == "chat-entry") {
        request.get("chat")?.let { chat ->
          if (chat.isNotBlank()) {
            chatLines.add("${session.name}: $chat")
            synchronized(chatLines) {
              while (chatLines.size > CHAT_LINES) {
                chatLines.remove()
              }
            }

            for (connection in PartialsConnections.partialConnections.values) {
              connection.sendPartial(renderChatLines)
            }
          }
        }
        update(chatInput)
      }
    }

    return null
  }

  override fun Builder.content(exchange: HttpServerExchange) {
    div("container") {
      h1 {
        + "Hello ${session.name}"
      }
      partial(renderChatLines)
      partial(chatInput)
    }
  }

  val chatInput by partial { _, _ ->
    div {
      label {
        htmlFor = "name"
        +"Chat input"
      }
      input {
        type = InputType.text
        id = "chat"
        name = "chat"
        value = ""

        attributes["onkeydown"] =
          "if (event.keyCode == 13) { event.preventDefault(); this.nextElementSibling.click(); }"

        onSubmit("action" to "chat-entry")
      }
      button {
        type = ButtonType.button

        onClick("action" to "chat-entry")

        +"Chat"
      }
    }

  }
}

val renderChatLines by partial { _, _ ->
  div {
    hr { }
    for (line in chatLines) {
      div {
        +line
      }
    }
    if (chatLines.size < CHAT_LINES) {
      repeat(CHAT_LINES - chatLines.size) {
        div {
          + "\u00A0"
        }
      }
    }
    hr { }
  }
}
