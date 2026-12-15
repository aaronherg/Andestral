(() => {
    const baseUrl = window.AppConfig?.apiBaseUrl ?? "";
    window.ApiService = Object.freeze({
        async getAllPages(page = 1, size = 20) {
            const response = await fetch(`${baseUrl}/default/getAllPages`, {
                method: "POST",
                headers: { Accept: "application/json", "Content-Type": "application/json" },
                body: JSON.stringify({ page, size })
            });
            if (!response.ok) throw new Error(`La API respondió con estado ${response.status}`);
            return response.json();
        }
    });
})();