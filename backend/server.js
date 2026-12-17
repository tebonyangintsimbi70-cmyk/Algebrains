/**
 * Algebrain Standalone Backend Proxy for Ollama Cloud
 * Model: deepseek-v4.1-flash
 * 
 * Securely proxies calls to https://ollama.com/api/chat
 * Protects OLLAMA_API_KEY on the server side without exposing it to client-side code.
 */

const express = require('express');
const cors = require('cors');
require('dotenv').config();

const app = express();
const PORT = process.env.PORT || 3000;
const OLLAMA_BASE_URL = process.env.OLLAMA_API_BASE_URL || 'https://ollama.com';
const OLLAMA_API_KEY = process.env.OLLAMA_API_KEY;
const OLLAMA_MODEL = process.env.OLLAMA_MODEL || 'deepseek-v4.1-flash';

// Enable CORS for mobile apps and browser clients
app.use(cors({
  origin: '*',
  methods: ['GET', 'POST', 'OPTIONS'],
  allowedHeaders: ['Content-Type', 'Authorization', 'X-Requested-With']
}));

app.use(express.json({ limit: '10mb' }));

// Health check & Connection Diagnostic endpoint
app.get('/api/health', async (req, res) => {
  const startTime = Date.now();
  if (!OLLAMA_API_KEY || OLLAMA_API_KEY === 'YOUR_OLLAMA_API_KEY_HERE') {
    return res.status(200).json({
      status: 'warning',
      message: 'Proxy is running, but OLLAMA_API_KEY is not yet configured in server environment variables.',
      model: OLLAMA_MODEL,
      targetEndpoint: `${OLLAMA_BASE_URL}/api/chat`,
      latencyMs: 0
    });
  }

  try {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 15000);

    const testPayload = {
      model: OLLAMA_MODEL,
      messages: [{ role: 'user', content: 'ping' }],
      stream: false
    };

    const upstreamResponse = await fetch(`${OLLAMA_BASE_URL}/api/chat`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${OLLAMA_API_KEY}`
      },
      body: JSON.stringify(testPayload),
      signal: controller.signal
    });

    clearTimeout(timeout);
    const latencyMs = Date.now() - startTime;

    if (upstreamResponse.ok) {
      const data = await upstreamResponse.json();
      return res.status(200).json({
        status: 'ok',
        message: 'Successfully reached Ollama Cloud and verified model',
        model: OLLAMA_MODEL,
        latencyMs,
        responseSnippet: data.message?.content?.slice(0, 100) || 'Pong'
      });
    } else {
      const errText = await upstreamResponse.text();
      return res.status(upstreamResponse.status).json({
        status: 'upstream_error',
        statusCode: upstreamResponse.status,
        message: `Ollama Cloud rejected request: ${errText.slice(0, 200)}`,
        latencyMs
      });
    }
  } catch (err) {
    const latencyMs = Date.now() - startTime;
    return res.status(502).json({
      status: 'error',
      message: `Failed to connect to Ollama Cloud: ${err.message}`,
      latencyMs
    });
  }
});

// Proxy Chat Endpoint
app.post('/api/chat', async (req, res) => {
  if (!OLLAMA_API_KEY || OLLAMA_API_KEY === 'YOUR_OLLAMA_API_KEY_HERE') {
    return res.status(401).json({
      error: 'OLLAMA_API_KEY is not configured in server environment. Please set it in server-side .env'
    });
  }

  const { model = OLLAMA_MODEL, messages, stream = false, format, options } = req.body;

  if (!messages || !Array.isArray(messages)) {
    return res.status(400).json({ error: 'messages array is required' });
  }

  try {
    const controller = new AbortController();
    const timeout = setTimeout(() => controller.abort(), 90000); // 90s for detailed math generation

    const upstreamResponse = await fetch(`${OLLAMA_BASE_URL}/api/chat`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${OLLAMA_API_KEY}`
      },
      body: JSON.stringify({
        model,
        messages,
        stream,
        format,
        options
      }),
      signal: controller.signal
    });

    clearTimeout(timeout);

    if (!upstreamResponse.ok) {
      const errBody = await upstreamResponse.text();
      return res.status(upstreamResponse.status).send(errBody);
    }

    const data = await upstreamResponse.json();
    return res.status(200).json(data);
  } catch (err) {
    if (err.name === 'AbortError') {
      return res.status(504).json({ error: 'Gateway timeout: Ollama Cloud took too long to generate math response.' });
    }
    return res.status(502).json({ error: `Proxy upstream error: ${err.message}` });
  }
});

// Start listening
if (process.env.NODE_ENV !== 'test') {
  app.listen(PORT, () => {
    console.log(`[Algebrain Proxy] Running on port ${PORT}`);
    console.log(`[Algebrain Proxy] Upstream target: ${OLLAMA_BASE_URL}`);
    console.log(`[Algebrain Proxy] Model configured: ${OLLAMA_MODEL}`);
  });
}

module.exports = app;
