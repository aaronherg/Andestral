(() => {
    const root = document.documentElement;
    const toggle = document.querySelector("[data-theme-toggle]");
    const storedTheme = localStorage.getItem("app-theme");
    const theme = storedTheme === "light" || storedTheme === "dark"
        ? storedTheme
        : (window.matchMedia("(prefers-color-scheme: light)").matches ? "light" : "dark");

    function applyTheme(value) {
        root.dataset.theme = value;
        localStorage.setItem("app-theme", value);
        const next = value === "light" ? "oscuro" : "claro";
        toggle?.setAttribute("aria-label", `Cambiar a tema ${next}`);
        if (toggle) toggle.title = `Cambiar a tema ${next}`;
        document.querySelector('meta[name="theme-color"]')?.setAttribute(
            "content",
            value === "light" ? "#f4f7f5" : "#101615"
        );
    }

    applyTheme(theme);
    toggle?.addEventListener("click", () => {
        applyTheme(root.dataset.theme === "dark" ? "light" : "dark");
    });
})();
