export function SectionCard({ title, subtitle, actions, className = '', children }) {
  return (
    <section className={`section-card ${className}`}>
      <div className="section-head">
        <div>
          <p className="eyebrow">{subtitle}</p>
          <h3>{title}</h3>
        </div>
        {actions ? <div className="section-actions">{actions}</div> : null}
      </div>
      {children}
    </section>
  );
}
