// Script para exibir o popup temporariamente
document.addEventListener("DOMContentLoaded", function () {
    const popup = document.getElementById("error-popup");
    if (popup) {
        // Adiciona a classe 'show' para tornar o popup visível
        popup.classList.add("show");

        // Remove o popup após 5 segundos
        setTimeout(() => {
            popup.classList.remove("show");
        }, 10000); // Tempo em milissegundos
    }
});
