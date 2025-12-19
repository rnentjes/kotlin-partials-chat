package nl.astraeus.chat.page

import io.undertow.server.HttpServerExchange
import kotlinx.html.*
import nl.astraeus.chat.ChatSession
import nl.astraeus.partials.web.*
import java.util.concurrent.ConcurrentLinkedQueue

const val CHAT_LINES = 25
val chatLines = ConcurrentLinkedQueue<String>()

class ChatPage(
  request: Request,
  session: ChatSession,
  // We don't need any data for this page
  data: NoData,
) : HeadPage<NoData>(
  request,
  session,
  data,
) {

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
              connection.sendPartials({ renderChatLines() })
            }
          }
        }
        refresh("chat-input")
      }
    }

    return null
  }

  override fun Builder.content(exchange: HttpServerExchange) {
    div("container") {
      h1 {
        + "Hello ${session.name}"
      }
      renderChatLines()
      div {
        id = "chat-input"
        label {
          htmlFor = "name"
          + "Chat input"
        }
        input {
          type = InputType.text
          id = "chat"
          name = "chat"
          value = ""

          attributes["onkeydown"] = "if (event.keyCode == 13) { event.preventDefault(); this.nextElementSibling.click(); }"

          onSubmit("action" to "chat-entry")
        }
        button {
          type = ButtonType.button

          onClick("action" to "chat-entry")

          + "Chat"
        }
      }
    }
  }

}

private fun HtmlBlockTag.renderChatLines() {
  div {
    id = "chat-lines"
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
