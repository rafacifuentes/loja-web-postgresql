<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Finalizar Pedido - Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo">
    <div class="container topo-conteudo">
        <div><h1>Loja Web</h1><span>Programação para Web I</span></div>
        <nav class="menu">
            <a href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a class="ativo" href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
            <span>Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/></span>
            <form action="${pageContext.request.contextPath}/logout" method="post" style="display:inline">
                <button class="btn btn-secundario" type="submit">Sair</button>
            </form>
        </nav>
    </div>
</header>

<main class="container secao">
    <div class="titulo-pagina">
        <div><h2>Finalizar pedido</h2><p>Confira os dados antes de confirmar a compra.</p></div>
    </div>

    <c:if test="${not empty erro}"><div class="aviso" role="alert"><c:out value="${erro}"/></div></c:if>

    <section class="card" style="margin-bottom:22px">
        <h3>Cliente</h3>
        <p><strong>Nome:</strong> <c:out value="${sessionScope.usuarioLogado.nome}"/></p>
        <p><strong>E-mail:</strong> <c:out value="${sessionScope.usuarioLogado.email}"/></p>
    </section>

    <section class="card">
        <h3>Itens do pedido</h3>
        <div style="overflow-x:auto">
            <table>
                <thead><tr><th>Produto</th><th>Quantidade</th><th>Preço unitário</th><th>Subtotal</th></tr></thead>
                <tbody>
                <c:forEach var="item" items="${itens}">
                    <tr>
                        <td><c:out value="${item.produto.nome}"/></td>
                        <td><c:out value="${item.quantidade}"/></td>
                        <td><fmt:formatNumber value="${item.produto.preco}" type="currency" currencySymbol="R$"/></td>
                        <td><fmt:formatNumber value="${item.subtotal}" type="currency" currencySymbol="R$"/></td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
        <p style="text-align:right;margin-top:24px"><strong>Quantidade de itens:</strong> ${quantidadeTotal}</p>
        <p style="text-align:right"><strong>Valor total:</strong> <fmt:formatNumber value="${valorTotal}" type="currency" currencySymbol="R$"/></p>
    </section>

    <div class="hero-acoes">
        <form action="${pageContext.request.contextPath}/pedidos" method="post">
            <button class="btn btn-primario" type="submit">Confirmar pedido</button>
        </form>
        <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Voltar ao carrinho</a>
    </div>
</main>
<footer><div class="container">Programação para Web I</div></footer>
</body>
</html>
