const items = [
  ["hasLowercase", "Contains lowercase letter"],
  ["hasUppercase", "Contains uppercase letter"],
  ["hasNumber", "Contains number"],
  ["hasSpecial", "Contains special character"],
  ["minLength", "Minimum 12 characters"]
];

export function PasswordChecklist({ checklist }) {
  return (
    <div className="checklist">
      {items.map(([key, label]) => {
        const valid = checklist[key];
        return (
          <div key={key} className={`checklist-item ${valid ? "valid" : "invalid"}`}>
            <span>{valid ? "✔" : "✖"}</span>
            <span>{label}</span>
          </div>
        );
      })}
    </div>
  );
}

