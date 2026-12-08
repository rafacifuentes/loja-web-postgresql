<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<fmt:setLocale value="pt_BR" />
<!DOCTYPE html>
<html lang="pt-BR"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1.0"><title>Meus pedidos - Loja Web</title>
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css"></head><body>
<header class="topo"><div class="container topo-conteudo"><div><h1>Loja Web</h1><span>Programação para Web I</span></div><nav class="menu"><a href="${pageContext.request.contextPath}/">Início</a><a href="${pageContext.request.contextPath}/produtos">Produtos</a><a class="ativo" href="${pageContext.request.contextPath}/pedidos">Meus pedidos</a></nav></div></header>
<main class="container secao"><div class="titulo-pagina"><div><h2>Meus pedidos</h2><p>Histórico de compras desta conta.</p></div></div>
<c:choose><c:when test="${empty pedidos}"><div class="aviso">Você ainda não realizou pedidos.</div></c:when><c:otherwise>
<div class="card" style="overflow-x:auto"><table><thead><tr><th>Pedido</th><th>Data e hora</th><th>Total</th><th>Detalhe</th></tr></thead><tbody>
<c:forEach var="pedido" items="${pedidos}"><tr><td>#${pedido.id}</td><td><fmt:formatDate value="${pedido.dataHora}" pattern="dd/MM/yyyy HH:mm"/></td><td><fmt:formatNumber value="${pedido.total}" type="currency" currencySymbol="R$"/></td><td><a href="${pageContext.request.contextPath}/pedidos?id=${pedido.id}">Visualizar</a></td></tr></c:forEach>
</tbody></table></div></c:otherwise></c:choose>
<div class="hero-acoes"><a class="btn btn-primario" href="${pageContext.request.contextPath}/produtos">Ver produtos</a><a class="btn btn-secundario" href="${pageContext.request.contextPath}/carrinho">Carrinho</a></div>
</main><footer><div class="container">Programação para Web I</div></footer></body></html>
