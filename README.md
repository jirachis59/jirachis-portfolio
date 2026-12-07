# Jirachis Adisu — Premium Portfolio

A responsive, recruiter-focused personal portfolio built with Next.js 16, React 19, TypeScript, Tailwind CSS 4, Motion, and Lucide React.

## Run locally (Windows PowerShell)

```powershell
npm install
npm run dev
```

Open http://localhost:3000.

## Production build

```powershell
npm run build
npm run start
```

## Included

- Premium light visual direction with blue accents
- Supplied profile photograph at `public/jirachis-adisu.webp`
- Responsive navigation and mobile menu
- About, skills, projects, education, and contact sections
- Verified GitHub repositories and LinkedIn/email links
- Motion-powered hero entrance and hover interactions
- SEO metadata and accessibility-minded markup

## Before publishing

1. Add a real CV PDF as `public/Jirachis-Adisu-CV.pdf`, then change the “Request CV” buttons to a download link if you want direct downloads.
2. Add project screenshots and live demo URLs only when you have verified ones.
3. Confirm the education wording and add dates only if accurate.
4. Replace `https://example.com` in `app/layout.tsx` with your final deployed domain after deployment.
5. If you later want a contact form that sends messages, connect a server-side email service and keep its API key in environment variables. The current contact action opens the visitor's email app.
