package com.vishalmeena.sarthi.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/** Azure Speech: turns answers into speech and speech into words, with the person's own key. */
public final class AzureVoice {
    /** The voices used when the person names none: Indian English, and Hindi for Hindi words. */
    public static final String ENGLISH = "en-IN-AartiNeural", HINDI = "hi-IN-SwaraNeural";
    static final String VERSION = "2025-10-15";

    /** Azure did not take the request. status says why: 401 the key or the region, 429 the limit, 400 often the voice. */
    public static final class Refused extends IOException {
        public final int status;
        Refused(int status) { super("Azure answered with status " + status + "."); this.status = status; }

        /** In words the person can act on. */
        public String plain() {
            return status == 401 || status == 403 ? "Azure did not accept the key. Check the key and the region."
                    : status == 429 ? "Your Azure account has reached its limit for now."
                    // Azure answers this way for a region that has no speech service at all, such as southindia.
                    : status == 503 ? "Azure has no speech service in that region right now. In India, use a Speech resource in centralindia."
                    : status == 400 || status == 404 ? "Azure does not know that voice." : "Azure did not answer.";
        }
    }

    private AzureVoice() {}

    /** A region as Azure writes it, such as centralindia. It becomes part of the address, so nothing else passes. */
    public static boolean region(String s) { return s != null && s.matches("[a-z0-9]{4,30}"); }

    /** A voice name such as en-IN-AartiNeural. */
    public static boolean voice(String s) { return s != null && s.matches("[a-z]{2,3}-[A-Z]{2}-[A-Za-z0-9:]{3,60}"); }

    /** The address of the person's own Azure resource, without a slash at the end, or empty when it is not one. The key only ever goes to Azure. */
    public static String address(String s) {
        String a = s == null ? "" : s.trim().replaceAll("/+$", "");
        return a.matches("https://[a-z0-9-]{2,64}\\.(cognitiveservices\\.azure\\.com|api\\.cognitive\\.microsoft\\.com)") ? a : "";
    }

    /** The chosen voice, or one that fits the words: Hindi script or Hindi in English letters gets the Hindi voice. */
    public static String voiceFor(String chosen, String text) {
        String c = chosen == null ? "" : chosen.trim();
        if (voice(c)) return c;
        for (int i = 0; i < text.length(); i++) if (text.charAt(i) >= '\u0900' && text.charAt(i) <= '\u097F') return HINDI;
        return GeminiVoice.hinglish(text) ? HINDI : ENGLISH;
    }

    static String ssml(String voice, String text) {
        String lang = voice.substring(0, voice.indexOf('-', voice.indexOf('-') + 1));
        String safe = text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("'", "&apos;").replace("\"", "&quot;");
        return "<speak version='1.0' xml:lang='" + lang + "'><voice name='" + voice + "'>" + safe + "</voice></speak>";
    }

    /** voice is an Azure voice name, or empty for the usual ones. The sound comes back as plain 24 kHz samples. */
    public static GeminiVoice.Sound speak(Http http, String key, String region, String voice, String style, String text) throws IOException {
        if (!region(region)) throw new IOException("The Azure region is missing or not a region.");
        Http.Request q = new Http.Request("POST", "https://" + region + ".tts.speech.microsoft.com/cognitiveservices/v1")
                .header("Ocp-Apim-Subscription-Key", key).header("Content-Type", "application/ssml+xml")
                .header("X-Microsoft-OutputFormat", "raw-24khz-16bit-mono-pcm").header("User-Agent", "Zoya");
        q.body = ssml(voiceFor(voice, text), Text.clip(text, 4000)).getBytes(Text.UTF8);
        q.timeoutMs = 30000;
        Http.Response r = http.send(q);
        if (!r.ok()) throw new Refused(r.status);
        if (r.body.length < 100) throw new IOException("Azure sent no sound.");
        GeminiVoice.Sound s = GeminiVoice.plain(r.body.length % 2 == 0 ? r.body : java.util.Arrays.copyOf(r.body, r.body.length - 1), 24000);
        return style.equals("machine") ? GeminiVoice.metal(s) : s;
    }

    /** What is said in a piece of sound, in English or Hindi, or empty when there are no words in it. */
    public static String hear(Http http, String key, String address, byte[] wav) throws IOException {
        String base = address(address);
        if (base.isEmpty()) throw new IOException("The Azure resource address is missing or not Azure's.");
        String edge = "sarthi" + Text.random(12);
        ByteArrayOutputStream b = new ByteArrayOutputStream(wav.length + 600);
        b.write(("--" + edge + "\r\nContent-Disposition: form-data; name=\"definition\"\r\nContent-Type: application/json\r\n\r\n"
                + Json.write(Json.obj("locales", Json.arr("en-IN", "hi-IN"))) + "\r\n").getBytes(Text.UTF8));
        b.write(("--" + edge + "\r\nContent-Disposition: form-data; name=\"audio\"; filename=\"said.wav\"\r\nContent-Type: audio/wav\r\n\r\n").getBytes(Text.UTF8));
        b.write(wav);
        b.write(("\r\n--" + edge + "--\r\n").getBytes(Text.UTF8));
        Http.Request q = new Http.Request("POST", base + "/speechtotext/transcriptions:transcribe?api-version=" + VERSION)
                .header("Ocp-Apim-Subscription-Key", key).header("Content-Type", "multipart/form-data; boundary=" + edge);
        q.body = b.toByteArray();
        q.timeoutMs = 20000;
        Http.Response r = http.send(q);
        if (!r.ok()) throw new Refused(r.status);
        try {
            List<Object> whole = Json.list(Json.parseObject(r.text()).get("combinedPhrases"));
            StringBuilder said = new StringBuilder();
            for (Object o : whole) {
                Map<String, Object> m = Json.map(o);
                said.append(Json.str(m, "text")).append(' ');
            }
            return Text.oneLine(said.toString());
        } catch (Json.ParseException e) {
            throw new IOException("Azure's answer could not be read.");
        }
    }
}
