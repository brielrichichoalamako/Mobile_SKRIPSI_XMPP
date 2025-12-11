package com.unhas.skripsi_xmpp

import android.util.Log
import org.jivesoftware.smack.AbstractXMPPConnection
import org.jivesoftware.smack.ConnectionConfiguration
import org.jivesoftware.smack.chat2.ChatManager
import org.jivesoftware.smack.filter.StanzaTypeFilter
import org.jivesoftware.smack.packet.Message
import org.jivesoftware.smack.tcp.XMPPTCPConnection
import org.jivesoftware.smack.tcp.XMPPTCPConnectionConfiguration

object XmppManager {

    private const val TAG = "XmppManager"

    // ==== KONFIG SERVER ====
    private const val XMPP_DOMAIN = "briel-pc.local"   // domain Openfire
    private const val XMPP_HOST   = "172.20.10.6"      // IP PC Openfire (tethering)
    private const val XMPP_PORT   = 5222               // port client-to-server

    private const val USERNAME    = "mobile"           // user Android
    private const val PASSWORD    = "mobilepass"       // password Android
    // ========================

    /**
     * Dipanggil UI ketika ada pesan baru.
     * from = "esp32@briel-pc.local"
     * body = JSON string dari ESP32.
     */
    var onMessageReceivedListener: ((from: String, body: String) -> Unit)? = null

    @Volatile
    private var connection: AbstractXMPPConnection? = null

    fun connectAndLogin(onResult: (Boolean, String) -> Unit) {
        val existing = connection
        if (existing != null && existing.isConnected && existing.isAuthenticated) {
            onResult(true, "Sudah terhubung sebagai ${existing.user}")
            return
        }

        val config = XMPPTCPConnectionConfiguration.builder()
            .setXmppDomain(XMPP_DOMAIN)
            .setHost(XMPP_HOST)
            .setPort(XMPP_PORT)
            // TLS dimatikan untuk jaringan lokal (biar nggak SSLHandshakeException)
            .setSecurityMode(ConnectionConfiguration.SecurityMode.disabled)
            .setCompressionEnabled(false)
            .setSendPresence(true)
            .setResource("android")
            .setUsernameAndPassword(USERNAME, PASSWORD)
            .build()

        val conn = XMPPTCPConnection(config)
        connection = conn

        Thread {
            try {
                Log.d(TAG, "Connecting to XMPP $XMPP_HOST:$XMPP_PORT ...")
                conn.connect()
                Log.d(TAG, "Connected, logging in...")
                conn.login()
                Log.d(TAG, "Logged in as ${conn.user}")

                setupIncomingListeners(conn)

                onResult(true, "Terhubung sebagai ${conn.user}")
            } catch (e: Exception) {
                Log.e(TAG, "Error connect/login", e)
                onResult(false, "Error:\n${e.javaClass.simpleName}:\n${e.message}")
                try { conn.disconnect() } catch (_: Exception) {}
                connection = null
            }
        }.start()
    }

    private fun setupIncomingListeners(conn: AbstractXMPPConnection) {
        // (Opsional) masih boleh pakai ChatManager, tapi sekarang kita juga
        // pakai listener mentah supaya tidak ketinggalan pesan apa pun.
        val chatManager = ChatManager.getInstanceFor(conn)
        chatManager.addIncomingListener { from, message, _ ->
            val body = message.body ?: return@addIncomingListener
            Log.d(TAG, "ChatManager msg from $from: $body")
            onMessageReceivedListener?.invoke(from.asBareJid().toString(), body)
        }

        // Listener mentah untuk SEMUA stanza <message>
        conn.addAsyncStanzaListener({ stanza ->
            val msg = stanza as? Message ?: return@addAsyncStanzaListener
            val body = msg.body ?: return@addAsyncStanzaListener
            Log.d(TAG, "Raw stanza msg from ${msg.from}: $body")
            onMessageReceivedListener?.invoke(msg.from.asBareJid().toString(), body)
        }, StanzaTypeFilter(Message::class.java))

        Log.d(TAG, "Incoming listeners registered.")
    }

    fun disconnect() {
        try {
            connection?.disconnect()
        } catch (_: Exception) {
        } finally {
            connection = null
        }
    }
}
