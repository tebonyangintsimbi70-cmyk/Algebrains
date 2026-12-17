# Algebrain AI Question Studio
### South African CAPS Mathematics (Grades 10–12) Assessment & Question Generation Engine

Welcome to the **Algebrain AI Question Studio**. This standalone educational assessment system is engineered specifically for South African educators teaching the Department of Basic Education (DBE) Curriculum and Assessment Policy Statement (CAPS) Mathematics syllabus for Grades 10, 11, and 12.

---

## 1. Where to Configure Your Ollama Cloud API Key

You can configure your Ollama API key securely using either of two methods:

### Method A: In Google AI Studio Secrets Panel (Recommended)
1. In the AI Studio user interface, open the **Secrets Panel** (top-right or project settings).
2. Add a new secret with the name:
   ```env
   OLLAMA_API_KEY
   ```
3. Paste your Ollama Cloud API key into the value field and save.
4. The Secrets Gradle Plugin automatically injects this secret at build time via `BuildConfig.OLLAMA_API_KEY`.
5. Verify in the app: Go to the **AI Settings** tab and tap **"Test Ollama Cloud Connection"**.

### Method B: In Local Development (`.env` file)
1. Copy `.env.example` to `.env`:
   ```bash
   cp .env.example .env
   ```
2. Edit `.env` and fill in your actual key:
   ```properties
   OLLAMA_API_KEY=your_actual_ollama_key_here
   OLLAMA_API_BASE_URL=https://ollama.com
   OLLAMA_MODEL=deepseek-v4.1-flash
   ```
3. **Security Guarantee:** The `.env` file is included in `.gitignore` and is never committed to version control. The key is never exposed in browser scripts or frontend HTML.

---

## 2. Standalone Backend Proxy (Free-Tier Hosting)

To ensure zero key exposure to client devices when deploying Algebrain as a web service or multi-user system, a ready-to-run proxy backend is included in `/backend`.

### Option 1: Cloudflare Workers (100% Free Tier - 100,000 requests/day)
1. Sign up for a free account at [cloudflare.com](https://dash.cloudflare.com).
2. Go to **Workers & Pages** -> **Create Application** -> **Create Worker**.
3. Paste the contents of `backend/cloudflare-worker.js` into the code editor.
4. Under **Settings** -> **Variables & Secrets**, add an Encrypted Secret:
   - Variable name: `OLLAMA_API_KEY`
   - Value: Your Ollama Cloud API Key
5. Tap **Deploy**. You will receive an endpoint like `https://algebrain-proxy.yourname.workers.dev`.
6. In the Algebrain Android app (**AI Settings** tab), paste your Cloudflare Worker URL into **"Proxy Backend URL"** and tap **Apply**.

### Option 2: Local Node.js or Render / Railway / Vercel
1. Navigate to `/backend`:
   ```bash
   cd backend
   npm install
   ```
2. Create `.env` in `/backend`:
   ```env
   OLLAMA_API_KEY=your_ollama_key_here
   OLLAMA_API_BASE_URL=https://ollama.com
   OLLAMA_MODEL=deepseek-v4.1-flash
   PORT=3000
   ```
3. Start the proxy:
   ```bash
   npm start
   ```
4. Health check endpoint: `http://localhost:3000/api/health`

---

## 3. Core Features of Algebrain Question Studio

### A. CAPS Question Generator (Grades 10–12)
- **Grade Selection**: Grade 10, Grade 11, Grade 12.
- **Topic & Subtopic Alignment**:
  - **Grade 10**: Algebraic factorisation, linear & quadratic equations, exponents & surds, number patterns, functions, financial maths, trigonometry, Euclidean geometry.
  - **Grade 11**: Quadratic equations & inequalities, completing square, surd equations, nature of roots, circle geometry theorems, reduction formulae, general solutions.
  - **Grade 12**: Differential calculus from first principles, cubic polynomials, sequences & series ($S_n$, $S_\infty$, sigma notation), functions & inverses, compound & double angle trigonometry, 2D/3D problems, circle analytical geometry.
- **Cognitive Difficulties**: Easy (Routine), Medium (Complex Procedures), Difficult (Problem Solving).
- **Marking Memoranda**: Every generated question includes step-by-step worked solutions and marking guidelines with tick marks ($\checkmark$) allocated to specific steps.

### B. Examination Paper Converter (PDF & DOCX)
- Upload digital National Senior Certificate (NSC) or school examination papers in PDF or DOCX format.
- Automatically extracts question numbers (`Question 1`, `1.1`), question text, marks `[4]`, and infers CAPS topics.
- **Scanned Document Detection**: When an uploaded paper is a scanned image or photograph without selectable text, the app clearly alerts:
  > *"Scanned document detected: OCR required. This file appears to be a scanned image or photograph without an embedded text layer."*
  It provides an instant manual paste editor so teachers can quickly paste questions from OCR tools.

### C. Question Bank & Teacher Approval Workflow
- Clearly distinguishes **[AI-Generated Draft]** from **[Teacher-Approved ✓]**.
- Full question editor allows teachers to adjust questions, marks, and worked solutions before saving.
- **Export Test & Memo**: Formats tests with CAPS exam headers and instructions for printing or sharing.

---

## 4. Integration into Existing Algebrain Application
This module is built as an independent, modular feature. To integrate it into your primary Algebrain codebase:
1. Copy the package folders (`com.example.data.*` and `com.example.ui.*`) into your Algebrain source directory.
2. Add the Room entities (`QuestionEntity`, `ExamPaperEntity`) to your main Room database or keep `AppDatabase`.
3. Link the `GeneratorScreen`, `ExamConverterScreen`, and `QuestionBankScreen` into your main Algebrain navigation drawer or bottom navigation.
