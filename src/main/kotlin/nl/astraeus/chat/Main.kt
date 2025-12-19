package nl.astraeus.chat

import nl.astraeus.chat.page.ChatPage
import nl.astraeus.chat.page.WelcomePage
import nl.astraeus.partials.createPartialsServer
import nl.astraeus.partials.web.PartialsSession

// we only store the chat name of the user in the session
class ChatSession(
  var name: String = "",
) : PartialsSession()

fun main() {
  val server = createPartialsServer(
    8888,
    // this is the session factory
    { ChatSession() },
    // first entry is also the default page
    "/welcome" to WelcomePage::class,
    "/chat" to ChatPage::class,
    // resources are placed directly in src/main/resources folder
    resourceBasePath = "",
  )

  server.start()
}
