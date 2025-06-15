import { homeViews } from "../views/homeViews.js";

// Simula o container principal onde o conteúdo será inserido
function createMainContentMock() {
    const div = document.createElement('div');
    div.id = "mainContent";
    document.body.appendChild(div);
    return div;
}

describe('Home View Function', () => {

    it('should render the home view correctly', () => {
        const mainContent = createMainContentMock();

        // Executa a função a testar
        homeViews.viewHome(mainContent);

        const container = mainContent.querySelector('.container.mt-4');
        if (!container) throw new Error("Container principal não foi criado");

        const title = container.querySelector('h1');
        if (!title || title.textContent !== "ISEL Padel Management App") {
            throw new Error("Título incorreto");
        }

        const image = container.querySelector('img');
        if (!image || !image.src.includes("cdn-icons-png.flaticon.com")) {
            throw new Error("Imagem não encontrada ou URL incorreta");
        }

        const paragraphs = container.querySelectorAll('p');
        if (paragraphs.length < 2) throw new Error("Parágrafos de rodapé não encontrados");

        if (paragraphs[0].textContent !== "Made by: Pedro Monteiro, Ruben Duarte") {
            throw new Error("Texto de autores incorreto");
        }

        if (paragraphs[1].textContent !== "V 1.0.0") {
            throw new Error("Texto de versão incorreto");
        }

        const button = container.querySelector('a');
        if (!button || button.textContent !== "View Clubs") {
            throw new Error("Botão de 'View Clubs' não encontrado ou texto incorreto");
        }

        if (button.getAttribute('href') !== '#clubs') {
            throw new Error("Href do botão está incorreto");
        }
    });

});
