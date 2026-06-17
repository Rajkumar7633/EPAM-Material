"use client";

export default function CandidateError({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <div
      style={{
        minHeight: "100vh",
        background: "#020617",
        color: "#fecaca",
        padding: 24,
        fontFamily: "system-ui, sans-serif",
      }}
    >
      <h1 style={{ fontSize: 18, marginBottom: 8 }}>Something went wrong</h1>
      <pre style={{ fontSize: 13, opacity: 0.9, whiteSpace: "pre-wrap" }}>{error.message}</pre>
      <button
        type="button"
        onClick={() => reset()}
        style={{
          marginTop: 16,
          padding: "10px 16px",
          borderRadius: 8,
          border: "1px solid #64748b",
          background: "#0f172a",
          color: "#e2e8f0",
          cursor: "pointer",
        }}
      >
        Try again
      </button>
    </div>
  );
}
