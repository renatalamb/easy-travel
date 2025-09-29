document.addEventListener('DOMContentLoaded', function() {

    // Procura o campo de input com o id="cardNumber"
    const cardNumberInput = document.getElementById('cardNumber');

    // Se o campo existir na página...
    if (cardNumberInput) {
        // Adiciona um "ouvinte" que é acionado sempre que o utilizador digita algo
        cardNumberInput.addEventListener('input', function (e) {

            // 1. Remove tudo o que não for um dígito e limita a 16 caracteres
            let value = e.target.value.replace(/\D/g, '').substring(0, 16);

            // 2. Separa o valor em grupos de 4 dígitos
            let groups = value.match(/.{1,4}/g);

            // 3. Junta os grupos com um espaço e atualiza o valor do campo
            if (groups) {
                e.target.value = groups.join(' ');
            } else {
                e.target.value = '';
            }
        });
    }
});