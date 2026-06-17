export default function AdminHomePage() {
  return (
    <main className="page-shell">
      <section className="hero-card">
        <div>
          <p className="eyebrow">CodEval Admin Console</p>
          <h1>Manage assessments with confidence.</h1>
          <p className="eyebrow-text">
            Create tests, monitor live coding sessions, review reports, and keep
            exam integrity under control.
          </p>
        </div>
        <div className="hero-actions">
          <a className="button-solid" href="/login">
            Login
          </a>
          <a className="button-outline" href="/signup">
            Sign up
          </a>
        </div>
      </section>

      <section className="feature-grid">
        {[
          {
            title: "AI question generation",
            description:
              "Build assessment content faster with an intelligent question creation workflow.",
          },
          {
            title: "Live monitoring",
            description:
              "Track active candidates, submissions, and proctoring flags in real time.",
          },
          {
            title: "Secure exam mode",
            description:
              "Use locked environments, timed sessions, and hidden test case evaluation.",
          },
          {
            title: "Scoring analytics",
            description:
              "Review candidate performance and leaderboard insights after each test.",
          },
        ].map((feature) => (
          <article key={feature.title} className="feature-card">
            <h2>{feature.title}</h2>
            <p>{feature.description}</p>
          </article>
        ))}
      </section>
    </main>
  );
}
