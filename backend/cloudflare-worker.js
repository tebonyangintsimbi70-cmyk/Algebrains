/**
 * Algebrain Cloudflare Worker Proxy (100% Free Tier)
 * 
 * Free-tier serverless proxy for Ollama Cloud (deepseek-v4.1-flash).
 * Deploy in 2 minutes via Cloudflare Dashboard or Wrangler.
 */

export default {
  async fetch(request, env, ctx) {
    // Handle CORS preflight
    if (request.method === 'OPTIONS') {
      return new Response(null, {
        headers: {
          'Access-Control-Allow-Origin': '*',
          'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
          'Access-Control-Allow-Headers': 'Content-Type, Authorization',
          'Access-Control-Max-Age': '86400',
        },
      });
    }

    const url = new URL(request.url);

    // Health check endpoint
    if (url.pathname === '/api/health' && request.method === 'GET') {
      const apiKey = env.OLLAMA_API_KEY;
      if (!apiKey) {
        return jsonResponse({
          status: 'warning',
          message: 'Cloudflare Worker is live, but OLLAMA_API_KEY secret is not set in Worker environment variables.'
        }, 200);
      }

      try {
        const testRes = await fetch('https://ollama.com/api/chat', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${apiKey}`
          },
          body: JSON.stringify({
            model: 'deepseek-v4.1-flash',
            messages: [{ role: 'user', content: 'ping' }],
            stream: false
          })
        });

        if (testRes.ok) {
          return jsonResponse({ status: 'ok', message: 'Connected to Ollama Cloud successfully via Cloudflare Worker!' }, 200);
        } else {
          return jsonResponse({ status: 'upstream_error', code: testRes.status }, testRes.status);
        }
      } catch (err) {
        return jsonResponse({ status: 'error', message: err.message }, 502);
      }
    }

    // Proxy Chat Endpoint
    if (url.pathname === '/api/chat' && request.method === 'POST') {
      const apiKey = env.OLLAMA_API_KEY;
      if (!apiKey) {
        return jsonResponse({ error: 'OLLAMA_API_KEY secret missing in Cloudflare Worker environment.' }, 401);
      }

      const body = await request.json();

      try {
        const upstream = await fetch('https://ollama.com/api/chat', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Authorization': `Bearer ${apiKey}`
          },
          body: JSON.stringify(body)
        });

        const data = await upstream.text();
        return new Response(data, {
          status: upstream.status,
          headers: {
            'Content-Type': 'application/json',
            'Access-Control-Allow-Origin': '*'
          }
        });
      } catch (e) {
        return jsonResponse({ error: `Proxy fetch failed: ${e.message}` }, 502);
      }
    }

    return new Response('Algebrain Ollama Proxy Live', { status: 200 });
  }
};

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      'Content-Type': 'application/json',
      'Access-Control-Allow-Origin': '*'
    }
  });
}
