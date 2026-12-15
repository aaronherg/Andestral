(() => {
    const root = document.documentElement;
    const appRoot = document.getElementById("app-root");
    const themeToggle = document.querySelector("[data-theme-toggle]");
    const minimumLoadingTime = 3000;
    const startedAt = performance.now();

    function preferredTheme() {
        const savedTheme = localStorage.getItem("app-theme");
        if (savedTheme === "light" || savedTheme === "dark") return savedTheme;
        return window.matchMedia("(prefers-color-scheme: light)").matches ? "light" : "dark";
    }

    function setTheme(theme) {
        const selectedTheme = theme === "light" ? "light" : "dark";
        root.dataset.theme = selectedTheme;
        localStorage.setItem("app-theme", selectedTheme);
        if (themeToggle) {
            const nextTheme = selectedTheme === "light" ? "oscuro" : "claro";
            themeToggle.setAttribute("aria-label", `Cambiar a tema ${nextTheme}`);
            themeToggle.title = `Cambiar a tema ${nextTheme}`;
        }
        document.querySelector('meta[name="theme-color"]')?.setAttribute(
            "content",
            selectedTheme === "light" ? "#f4f7f5" : "#101615"
        );
    }

    setTheme(preferredTheme());
    themeToggle?.addEventListener("click", () => {
        setTheme(root.dataset.theme === "dark" ? "light" : "dark");
    });

    async function showWelcome() {
        const elapsed = performance.now() - startedAt;
        await new Promise((resolve) => window.setTimeout(resolve, Math.max(0, minimumLoadingTime - elapsed)));
        appRoot.querySelector(".boot-screen")?.classList.add("is-leaving");
        window.setTimeout(() => window.location.replace("pages/"), 420);
    }

    showWelcome();
})();