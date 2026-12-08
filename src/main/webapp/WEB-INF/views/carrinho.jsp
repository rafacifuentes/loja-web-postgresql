<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Carrinho - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo">
    <div class="container topo-conteudo">
        <div class="marca">
            <h1>Loja Web</h1>
            <span>Programação para Web I</span>
        </div>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a class="ativo" href="${pageContext.request.contextPath}/carrinho">Carrinho <span class="contador"><c:out value="${quantidadeTotal}"/></span></a>
            <span class="usuario-menu">Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/></span>
            <form action="${pageContext.request.contextPath}/logout" method="post" class="form-sair">
                <button class="btn btn-secundario" type="submit">Sair</button>
            </form>
        </nav>
    </div>
</header>

<main class="container secao">
    <div class="titulo-pagina">
        <div>
            <h2>Meu carrinho</h2>
            <p>Revise os produtos e ajuste as quantidades antes de finalizar sua compra.</p>
        </div>
    </div>

    <div class="carrinho-layout">
        <section class="carrinho-produtos" aria-label="Itens do carrinho">
            <c:choose>
                <c:when test="${empty itens}">
                    <div class="aviso">Seu carrinho está vazio. <a href="${pageContext.request.contextPath}/produtos">Ver produtos</a> para começar.</div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="item" items="${itens}">
                        <article class="item-carrinho">
                            <div class="item-icone"><c:out value="${item.produto.icone}"/></div>
                            <div class="item-info">
                                <h3><c:out value="${item.produto.nome}"/></h3>
                                <span><fmt:formatNumber value="${item.produto.preco}" type="currency" currencySymbol="R$"/></span>
                            </div>
                            <div class="quantidade">
                                <span>Quantidade</span>
                                <div class="quantidade-controles">
                                    <form action="${pageContext.request.contextPath}/carrinho/itens" method="post">
                                        <input type="hidden" name="id" value="${item.produto.id}">
                                        <input type="hidden" name="operacao" value="diminuir">
                                        <button class="btn-quantidade" type="submit" aria-label="Diminuir quantidade de ${item.produto.nome}" ${item.quantidade le 1 ? 'disabled="disabled"' : ''}>−</button>
                                    </form>
                                    <strong class="quantidade-valor"><c:out value="${item.quantidade}"/></strong>
                                    <form action="${pageContext.request.contextPath}/carrinho/itens" method="post">
                                        <input type="hidden" name="id" value="${item.produto.id}">
                                        <input type="hidden" name="operacao" value="aumentar">
                                        <button class="btn-quantidade" type="submit" aria-label="Aumentar quantidade de ${item.produto.nome}">+</button>
                                    </form>
                                </div>
                            </div>
                            <div class="subtotal">
                                <span>Subtotal</span>
                                <strong><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="R$"/></strong>
                            </div>
                            <button class="btn-remover" type="button" data-id="${item.produto.id}">Remover</button>
                        </article>
                    </c:forEach>
                </c:otherwise>
            </c:choose>
        </section>

        <aside class="resumo">
            <h3>Resumo do pedido</h3>
            <div class="resumo-linha"><span>Itens</span><strong><c:out value="${quantidadeTotal}"/></strong></div>
            <div class="resumo-linha total"><span>Total</span><strong><fmt:formatNumber value="${valorTotal}" type="currency" currencySymbol="R$"/></strong></div>
            <a class="btn btn-secundario btn-bloco" href="${pageContext.request.contextPath}/produtos">Continuar comprando</a>
            <a class="btn btn-primario btn-bloco ${empty itens ? 'btn-desabilitado' : ''}" href="${pageContext.request.contextPath}/checkout" ${empty itens ? 'aria-disabled="true" tabindex="-1"' : ''}>Finalizar compra</a>
            <button id="limpar" class="btn btn-perigo btn-bloco" type="button" ${empty itens ? 'disabled="disabled"' : ''}>Limpar carrinho</button>
        </aside>
    </div>
</main>

<footer><div class="container">Programação para Web I</div></footer>
<script>
const base = '${pageContext.request.contextPath}';
async function apagar(url) {
    try {
        const resposta = await fetch(url, { method: 'DELETE' });
        if (!resposta.ok) throw new Error('HTTP ' + resposta.status);
        window.location.reload();
    } catch (erro) {
        alert('Não foi possível atualizar o carrinho: ' + erro.message);
    }
}
document.querySelectorAll('.btn-remover').forEach(botao => {
    botao.addEventListener('click', () => apagar(base + '/carrinho/itens?id=' + encodeURIComponent(botao.dataset.id)));
});
const limpar = document.getElementById('limpar');
if (limpar) limpar.addEventListener('click', () => apagar(base + '/carrinho'));
</script>
</body>
</html>
