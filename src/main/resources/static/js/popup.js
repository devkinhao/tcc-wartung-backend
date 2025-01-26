// Script para exibir o popup de erro temporariamente
document.addEventListener("DOMContentLoaded", function () {
    const popup = document.getElementById("erro-popup");
    if (popup) {
        // Adiciona a classe 'show' para tornar o popup visível
        popup.classList.add("show");

        // Remove o popup após 5 segundos
        setTimeout(() => {
            popup.classList.remove("show");
        }, 10000); // Tempo em milissegundos
    }
});


// Script para exibir o popup de sucesso temporariamente
document.addEventListener("DOMContentLoaded", function () {
    const popup = document.getElementById("sucesso-popup");
    if (popup) {
        // Adiciona a classe 'show' para tornar o popup visível
        popup.classList.add("show");

        // Remove o popup após 5 segundos
        setTimeout(() => {
            popup.classList.remove("show");
        }, 5000); // Tempo em milissegundos
    }
});

