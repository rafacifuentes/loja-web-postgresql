<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR" />
<!DOCTYPE html>
<html lang="pt-BR">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Loja Web</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
<header class="topo">
    <div class="container topo-conteudo">
        <div><h1>Loja Web</h1><span>Programação para Web I</span></div>
        <nav class="menu">
            <a class="ativo" href="${pageContext.request.contextPath}/">Início</a>
            <a href="${pageContext.request.contextPath}/produtos">Produtos</a>
            <a href="${pageContext.request.contextPath}/carrinho">Carrinho</a>
            <c:choose>
                <c:when test="${not empty sessionScope.usuarioLogado}">
                    <span>Olá, <c:out value="${sessionScope.usuarioLogado.nome}"/></span>
                    <a href="${pageContext.request.contextPath}/pedidos">Meus pedidos</a>
                    <form action="${pageContext.request.contextPath}/logout" method="post" style="display:inline">
                        <button class="btn btn-secundario" type="submit">Sair</button>
                    </form>
                </c:when>
                <c:otherwise><a class="btn btn-primario" href="${pageContext.request.contextPath}/login">Entrar</a></c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>

<main>
    <section class="hero">
        <div class="container">
            <span class="badge">Projeto Java Web</span>
            <h2>Sua loja de equipamentos de informática</h2>
            <p>Explore os produtos, monte seu carrinho e finalize seu pedido com segurança.</p>
            <div class="hero-acoes">
                <a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a>
                <a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Meu carrinho</a>
            </div>
        </div>
    </section>

    <section class="container secao">
        <h2>Conheça a aplicação</h2>
        <div class="cards">
            <article class="card"><h3>Produtos</h3><p>Consulte os equipamentos disponíveis no PostgreSQL.</p><a href="${pageContext.request.contextPath}/produtos">Ver produtos →</a></article>
            <article class="card"><h3>Carrinho</h3><p>Adicione produtos e mantenha suas escolhas durante a sessão.</p><a href="${pageContext.request.contextPath}/carrinho">Ver carrinho →</a></article>
            <article class="card"><h3>Pedidos</h3><p>Finalize sua compra e consulte o histórico dos pedidos.</p>
                <c:choose><c:when test="${not empty sessionScope.usuarioLogado}"><a href="${pageContext.request.contextPath}/pedidos">Meus pedidos →</a></c:when><c:otherwise><a href="${pageContext.request.contextPath}/login">Entrar →</a></c:otherwise></c:choose>
            </article>
        </div>
    </section>
</main>
<footer>
    <div class="container">
        Programação para Web I<br>
        Aplicação iniciada em:
        <strong><fmt:formatDate value="${applicationScope.inicioAplicacao}" pattern="dd/MM/yyyy HH:mm:ss"/></strong>
        &nbsp;|&nbsp; Sessões ativas: <strong><c:out value="${applicationScope.sessoesAtivas}"/></strong>
    </div>
</footer>
</body>
</html>
