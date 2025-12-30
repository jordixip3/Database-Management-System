package com.dbmanager.api;

import com.dbmanager.dao.TransactionDAO;
import com.dbmanager.model.Transaction;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/transactions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class TransactionResource {

    private final TransactionDAO transactionDAO = new TransactionDAO();

    @GET
    public Response getAllTransactions(@Context HttpServletRequest httpRequest) {
        if (!isAuthenticated(httpRequest)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        try {
            List<Transaction> transactions = transactionDAO.findAll();
            return Response.ok(transactions).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse(e.getMessage())).build();
        }
    }

    @GET
    @Path("/range")
    public Response getTransactionsByDateRange(
            @QueryParam("start") String start,
            @QueryParam("end") String end,
            @Context HttpServletRequest httpRequest) {

        if (!isAuthenticated(httpRequest)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        try {
            LocalDateTime startDate = LocalDateTime.parse(start);
            LocalDateTime endDate = LocalDateTime.parse(end);

            List<Transaction> transactions = transactionDAO.findByDateRange(startDate, endDate);
            return Response.ok(transactions).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse(e.getMessage())).build();
        }
    }

    @POST
    public Response createTransaction(Transaction transaction, @Context HttpServletRequest httpRequest) {
        if (!isAuthenticated(httpRequest)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        try {
            HttpSession session = httpRequest.getSession(false);
            Long userId = (Long) session.getAttribute("userId");

            transaction.setCreatedBy(userId);
            transaction.setTransactionDate(LocalDateTime.now());

            Transaction created = transactionDAO.create(transaction);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse(e.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateTransaction(@PathParam("id") Long id, Transaction transaction,
            @Context HttpServletRequest httpRequest) {
        if (!isAuthenticated(httpRequest)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        try {
            transaction.setId(id);
            transactionDAO.update(transaction);
            return Response.ok(transaction).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse(e.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response deleteTransaction(@PathParam("id") Long id, @Context HttpServletRequest httpRequest) {
        if (!isAuthenticated(httpRequest)) {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }

        try {
            transactionDAO.delete(id);
            return Response.ok(createSuccessResponse("Transaction deleted successfully")).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(createErrorResponse(e.getMessage())).build();
        }
    }

    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("userId") != null;
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        return response;
    }

    private Map<String, Object> createSuccessResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", message);
        return response;
    }
}
