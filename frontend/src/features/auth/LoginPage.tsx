import { FormEvent, useState } from "react";
import { useNavigate } from "react-router-dom";

export function LoginPage() {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const navigate = useNavigate();

  function submit(event: FormEvent) {
    event.preventDefault();
    if (!username || !password) {
      setError("Введите имя пользователя и пароль.");
      return;
    }
    localStorage.setItem("platformCredentials", JSON.stringify({ username, password }));
    setError("");
    navigate("/");
    window.location.reload();
  }

  return (
    <main className="login-shell">
      <form className="panel login-form" onSubmit={submit}>
        <p className="eyebrow">Test Prioritization Platform</p>
        <h1>Вход</h1>
        <input
          placeholder="Имя пользователя"
          value={username}
          onChange={event => setUsername(event.target.value)}
          autoComplete="username"
        />
        <input
          type="password"
          placeholder="Пароль"
          value={password}
          onChange={event => setPassword(event.target.value)}
          autoComplete="current-password"
        />
        {error && <p className="login-error">{error}</p>}
        <button type="submit">Войти</button>
      </form>
    </main>
  );
}
