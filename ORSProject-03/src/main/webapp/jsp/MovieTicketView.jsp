<%@page import="in.co.rays.project_3.controller.MovieTicketCtl"%>
<%@page import="in.co.rays.project_3.util.DataUtility"%>
<%@page import="in.co.rays.project_3.util.ServletUtility"%>
<%@page import="in.co.rays.project_3.util.HTMLUtility"%>
<%@page import="in.co.rays.project_3.controller.ORSView"%>
<%@page import="java.util.LinkedHashMap"%>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
    "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Movie Ticket View</title>
<meta name="viewport" content="width=device-width, initial-scale=1">
<style type="text/css">
.input-group-addon { box-shadow: 9px 8px 7px #001a33; }
.hm {
    background-image: url('<%=ORSView.APP_CONTEXT%>/img/user1.jpg');
    background-repeat: no-repeat;
    background-attachment: fixed;
    background-size: cover;
    padding-top: 75px;
}
</style>
</head>
<body class="hm">
<div class="header">
    <%@include file="Header.jsp"%>
    <%@include file="calendar.jsp"%>
</div>
<div>
<main>
<form action="<%=ORSView.MOVIE_TICKET_CTL%>" method="post">
<jsp:useBean id="dto" class="in.co.rays.project_3.dto.MovieTicketDTO" scope="request"></jsp:useBean>

<div class="row pt-3">
    <div class="col-md-4 mb-4"></div>
    <div class="col-md-4 mb-4">
        <div class="card input-group-addon">
            <div class="card-body">

                <%
                    if (dto.getTicketNumber() != null && dto.getId() > 0) {
                %>
                <h3 class="text-center default-text text-primary">Update Movie Ticket</h3>
                <% } else { %>
                <h3 class="text-center default-text text-primary">Add Movie Ticket</h3>
                <% } %>

                <H4 align="center">
                <% if (!ServletUtility.getSuccessMessage(request).equals("")) { %>
                <div class="alert alert-success alert-dismissible">
                    <button type="button" class="close" data-dismiss="alert">&times;</button>
                    <%=ServletUtility.getSuccessMessage(request)%>
                </div>
                <% } %>
                </H4>

                <H4 align="center">
                <% if (!ServletUtility.getErrorMessage(request).equals("")) { %>
                <div class="alert alert-danger alert-dismissible">
                    <button type="button" class="close" data-dismiss="alert">&times;</button>
                    <%=ServletUtility.getErrorMessage(request)%>
                </div>
                <% } %>
                </H4>

                <input type="hidden" name="id" value="<%=dto.getId()%>">
                <input type="hidden" name="createdBy" value="<%=dto.getCreatedBy()%>">
                <input type="hidden" name="modifiedBy" value="<%=dto.getModifiedBy()%>">
                <input type="hidden" name="createdDatetime" value="<%=DataUtility.getTimestamp(dto.getCreatedDatetime())%>">
                <input type="hidden" name="modifiedDatetime" value="<%=DataUtility.getTimestamp(dto.getModifiedDatetime())%>">

                <div class="md-form">

                    <!-- Ticket Number -->
                    <span class="pl-sm-5"><b>Ticket Number</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-ticket-alt grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <input type="text" class="form-control" name="ticketNumber"
                                placeholder="e.g. MT-001"
                                value="<%=DataUtility.getStringData(dto.getTicketNumber())%>">
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("ticketNumber", request)%></font><br>

                    <!-- Movie Name - Dropdown -->
                    <span class="pl-sm-5"><b>Movie Name</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-film grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <%
                                LinkedHashMap movieMap = new LinkedHashMap();
                                movieMap.put("Pathaan",          "Pathaan");
                                movieMap.put("Jawan",            "Jawan");
                                movieMap.put("Animal",           "Animal");
                                movieMap.put("Dunki",            "Dunki");
                                movieMap.put("Fighter",          "Fighter");
                                movieMap.put("Stree 2",          "Stree 2");
                                movieMap.put("Kalki 2898 AD",    "Kalki 2898 AD");
                                movieMap.put("Bhool Bhulaiyaa 3","Bhool Bhulaiyaa 3");
                                movieMap.put("Singham Again",    "Singham Again");
                                movieMap.put("Pushpa 2",         "Pushpa 2");
                                String movieDropdown = HTMLUtility.getList(
                                    "movieName",
                                    DataUtility.getStringData(dto.getMovieName()),
                                    movieMap
                                );
                            %>
                            <%=movieDropdown%>
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("movieName", request)%></font><br>

                    <!-- Customer Name -->
                    <span class="pl-sm-5"><b>Customer Name</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-user grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <input type="text" class="form-control" name="customerName"
                                placeholder="e.g. Rahul Sharma"
                                value="<%=DataUtility.getStringData(dto.getCustomerName())%>">
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("customerName", request)%></font><br>

                    <!-- Theater Name - Dropdown -->
                    <span class="pl-sm-5"><b>Theater Name</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-building grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <%
                                LinkedHashMap theaterMap = new LinkedHashMap();
                                theaterMap.put("PVR Cinemas",     "PVR Cinemas");
                                theaterMap.put("INOX",            "INOX");
                                theaterMap.put("Cinepolis",       "Cinepolis");
                                theaterMap.put("Miraj Cinemas",   "Miraj Cinemas");
                                theaterMap.put("Wave Cinemas",    "Wave Cinemas");
                                theaterMap.put("Carnival Cinemas","Carnival Cinemas");
                                String theaterDropdown = HTMLUtility.getList(
                                    "theaterName",
                                    DataUtility.getStringData(dto.getTheaterName()),
                                    theaterMap
                                );
                            %>
                            <%=theaterDropdown%>
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("theaterName", request)%></font><br>

                    <!-- Seat Number -->
                    <span class="pl-sm-5"><b>Seat Number</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-chair grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <input type="text" class="form-control" name="seatNumber"
                                placeholder="e.g. A12"
                                value="<%=DataUtility.getStringData(dto.getSeatNumber())%>">
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("seatNumber", request)%></font><br>

                    <!-- Ticket Price -->
                    <span class="pl-sm-5"><b>Ticket Price (&#8377;)</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-rupee-sign grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <input type="text" class="form-control" name="ticketPrice"
                                placeholder="e.g. 250"
                                value="<%=DataUtility.getStringData(dto.getTicketPrice())%>">
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("ticketPrice", request)%></font><br>

                    <!-- Booking Status - Dropdown -->
                    <span class="pl-sm-5"><b>Booking Status</b> <span style="color:red;">*</span></span><br>
                    <div class="col-sm-12">
                        <div class="input-group">
                            <div class="input-group-prepend">
                                <div class="input-group-text">
                                    <i class="fa fa-toggle-on grey-text" style="font-size:1rem;"></i>
                                </div>
                            </div>
                            <%
                                LinkedHashMap statusMap = new LinkedHashMap();
                                statusMap.put("Confirmed", "Confirmed");
                                statusMap.put("Pending",   "Pending");
                                statusMap.put("Cancelled", "Cancelled");
                                statusMap.put("Waitlisted","Waitlisted");
                                statusMap.put("Refunded",  "Refunded");
                                String statusDropdown = HTMLUtility.getList(
                                    "bookingStatus",
                                    DataUtility.getStringData(dto.getBookingStatus()),
                                    statusMap
                                );
                            %>
                            <%=statusDropdown%>
                        </div>
                    </div>
                    <font color="red" class="pl-sm-5"><%=ServletUtility.getErrorMessage("bookingStatus", request)%></font><br>

                    <!-- Buttons -->
                    <% if (dto.getTicketNumber() != null && dto.getId() > 0) { %>
                    <div class="text-center">
                        <input type="submit" name="operation" class="btn btn-success btn-md"
                            style="font-size:17px" value="<%=MovieTicketCtl.OP_UPDATE%>">
                        <input type="submit" name="operation" class="btn btn-warning btn-md"
                            style="font-size:17px" value="<%=MovieTicketCtl.OP_CANCEL%>">
                    </div>
                    <% } else { %>
                    <div class="text-center">
                        <input type="submit" name="operation" class="btn btn-success btn-md"
                            style="font-size:17px" value="<%=MovieTicketCtl.OP_SAVE%>">
                        <input type="submit" name="operation" class="btn btn-warning btn-md"
                            style="font-size:17px" value="<%=MovieTicketCtl.OP_RESET%>">
                    </div>
                    <% } %>

                </div>
            </div>
        </div>
    </div>
    <div class="col-md-4 mb-4"></div>
</div>
</form>
</main>
</div>
</body>
<%@include file="FooterView.jsp"%>
</html>
