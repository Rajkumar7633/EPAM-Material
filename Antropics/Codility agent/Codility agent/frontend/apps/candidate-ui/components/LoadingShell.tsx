/** Static shell for Suspense fallbacks (no hooks — avoids suspend deadlock). */
export function LoadingShell({ label }: { label: string }) {
  return (
    <div
      style={{
        minHeight: "100vh",
        backgroundColor: "#020617",
        color: "#94a3b8",
        display: "flex",
        alignItems: "center",
        justifyContent: "center",
        flexDirection: "column",
        gap: 12,
        fontFamily: "system-ui, sans-serif",
        padding: 24,
      }}
    >
      <div
        style={{
          width: 36,
          height: 36,
          border: "2px solid #22d3ee",
          borderTopColor: "transparent",
          borderRadius: "50%",
          animation: "cv-spin 0.8s linear infinite",
        }}
      />
      <p style={{ margin: 0, fontSize: 14 }}>{label}</p>
      <style dangerouslySetInnerHTML={{ __html: `@keyframes cv-spin { to { transform: rotate(360deg); } }` }} />
    </div>
  );
}
