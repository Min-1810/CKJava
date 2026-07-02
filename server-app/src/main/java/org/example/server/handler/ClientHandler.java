package org.example.server.handler;
import org.example.shared.dto.*;
import org.example.shared.model.*;
import org.example.server.config.AppLogger;
import org.example.server.security.SessionManager;
import org.example.server.service.*;
import java.io.*;
import java.net.Socket;
import java.util.Map;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final AuthService auth=new AuthService();
    private final ProductService ps=new ProductService();
    private final CustomerService cs=new CustomerService();
    private final OrderService os=new OrderService();
    private final UserService us=new UserService();
    private final AttendanceService as=new AttendanceService();
    private final PayrollService pays=new PayrollService();
    private final StockService ss=new StockService();
    private final VoucherService vs=new VoucherService();

    public ClientHandler(Socket s){socket=s;}

    @Override public void run(){
        String addr=socket.getRemoteSocketAddress().toString();
        AppLogger.info("Client: "+addr);
        try(ObjectOutputStream out=new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in=new ObjectInputStream(socket.getInputStream())){
            while(!socket.isClosed()){
                Object obj=in.readObject();if(!(obj instanceof Request req))break;
                AppLogger.info("["+addr+"] "+req.getAction());
                Response resp=dispatch(req);
                out.writeObject(resp);out.flush();out.reset();
            }
        }catch(Exception e){AppLogger.warn("Disconnected: "+addr);}
        finally{try{socket.close();}catch(Exception ignored){}}
    }

    @SuppressWarnings("unchecked")
    private Response dispatch(Request req){
        String action=req.getAction(),token=req.getToken();
        if("LOGIN".equals(action)) return auth.login((Map<String,String>)req.getData());

        User current = SessionManager.getUser(token);
        if(current==null) return Response.error("Phien dang nhap het han.");
        boolean admin = current.isAdmin();
        int myId = current.getId();

        return switch(action){
            case "LOGOUT"->auth.logout(token);

            // ===== SAN PHAM: ca admin va user deu xem duoc, chi admin sua/xoa =====
            case "GET_PRODUCTS"->ps.getAll((SearchFilter)req.getData());
            case "GET_PRODUCT"->ps.getById((int)req.getData());
            case "ADD_PRODUCT"->admin?ps.add((Product)req.getData()):Response.error("Khong co quyen.");
            case "UPDATE_PRODUCT"->admin?ps.update((Product)req.getData()):Response.error("Khong co quyen.");
            case "DELETE_PRODUCT"->admin?ps.delete((int)req.getData()):Response.error("Khong co quyen.");
            case "EXPORT_PRODUCTS_XML"->admin?ps.exportXml():Response.error("Khong co quyen.");
            case "IMPORT_PRODUCTS_XML"->admin?ps.importXml((String)req.getData()):Response.error("Khong co quyen.");

            // ===== KHACH HANG: ca admin va user xem + them duoc, chi admin sua/xoa =====
            case "GET_CUSTOMERS"->cs.getAll((SearchFilter)req.getData());
            case "GET_ALL_CUSTOMERS"->cs.getAll();
            case "ADD_CUSTOMER"->cs.add((Customer)req.getData()); // user duoc them KH
            case "UPDATE_CUSTOMER"->admin?cs.update((Customer)req.getData()):Response.error("Khong co quyen.");
            case "DELETE_CUSTOMER"->admin?cs.delete((int)req.getData()):Response.error("Khong co quyen.");
            case "EXPORT_CUSTOMERS_XML"->admin?cs.exportXml():Response.error("Khong co quyen.");
            case "IMPORT_CUSTOMERS_XML"->admin?cs.importXml((String)req.getData()):Response.error("Khong co quyen.");

            // ===== DON HANG: ca admin va user tao duoc, chi admin doi trang thai =====
            case "GET_ORDERS"->os.getAll((SearchFilter)req.getData());
            case "GET_ORDER"->os.getById((int)req.getData());
            case "CREATE_ORDER"->os.create((Order)req.getData());
            case "UPDATE_ORDER_STATUS"->admin?os.updateStatus((int)((Map<?,?>)req.getData()).get("orderId"),(String)((Map<?,?>)req.getData()).get("status")):Response.error("Khong co quyen.");
            case "GET_DASHBOARD"->os.getDashboard();

            // ===== TAI KHOAN: chi admin quan ly, user tu sua profile minh =====
            case "GET_USERS"->admin?us.getAll():Response.error("Khong co quyen.");
            case "GET_ALL_STAFF"->admin?us.getAllStaff():Response.error("Khong co quyen.");
            case "ADD_USER"->admin?us.add((Map<String,Object>)req.getData()):Response.error("Khong co quyen.");
            case "UPDATE_USER"->admin?us.update((User)req.getData()):Response.error("Khong co quyen.");
            case "DELETE_USER"->admin?us.delete((int)req.getData()):Response.error("Khong co quyen.");
            case "UPDATE_OWN_PROFILE"->{
                User profileUpdate=(User)req.getData();
                yield profileUpdate.getId()==myId ? us.updateOwnProfile(profileUpdate) : Response.error("Khong the sua thong tin nguoi khac.");
            }
            case "CHANGE_PASSWORD"->{
                Map<?,?> pwData=(Map<?,?>)req.getData();
                int targetUserId=(int)pwData.get("userId");
                yield (admin || targetUserId==myId) ? us.changePassword((Map<String,Object>)req.getData()) : Response.error("Khong co quyen.");
            }

            // ===== CHAM CONG: nhan vien tu check-in/out, admin xem tat ca + sua tay =====
            case "CHECK_IN"->as.checkIn(myId);
            case "CHECK_OUT"->as.checkOut(myId);
            case "GET_MY_ATTENDANCE_TODAY"->as.getToday(myId);
            case "GET_MY_ATTENDANCE_MONTH"->{
                Map<?,?> mData=(Map<?,?>)req.getData();
                yield as.getByUserMonth(myId,(int)mData.get("month"),(int)mData.get("year"));
            }
            case "GET_ALL_ATTENDANCE"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> mData=(Map<?,?>)req.getData();
                yield as.getAllByMonth((int)mData.get("month"),(int)mData.get("year"));
            }
            case "ADMIN_UPDATE_ATTENDANCE"->admin?as.adminUpdate((Attendance)req.getData()):Response.error("Khong co quyen.");

            // ===== LUONG: chi admin tinh va xem tat ca, user xem luong cua minh =====
            case "CALCULATE_PAYROLL"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> pData=(Map<?,?>)req.getData();
                yield pays.calculate((int)pData.get("userId"),(int)pData.get("month"),(int)pData.get("year"));
            }
            case "CALCULATE_ALL_PAYROLL"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> pData=(Map<?,?>)req.getData();
                yield pays.calculateAll((int)pData.get("month"),(int)pData.get("year"));
            }
            case "GET_PAYROLL_BY_MONTH"->{
                Map<?,?> pData=(Map<?,?>)req.getData();
                yield admin ? pays.getByMonth((int)pData.get("month"),(int)pData.get("year")) : Response.error("Khong co quyen.");
            }
            case "GET_MY_PAYROLL"->pays.getByUser(myId);
            case "MARK_PAYROLL_PAID"->admin?pays.markPaid((int)req.getData()):Response.error("Khong co quyen.");

            // ===== KHO: chi admin quan ly nhap/xuat/kiem ke, user chi xem canh bao =====
            case "CREATE_STOCK_TRANSACTION"->{
                if(!admin) yield Response.error("Khong co quyen.");
                StockTransaction txn=(StockTransaction)req.getData();
                txn.setCreatedByUserId(myId);
                yield ss.createTransaction(txn);
            }
            case "GET_STOCK_TRANSACTIONS"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> sData=(Map<?,?>)req.getData();
                yield ss.getTransactions((String)sData.get("type"),(int)sData.get("page"),(int)sData.get("pageSize"));
            }
            case "GET_LOW_STOCK"->ss.getLowStockProducts(); // ca admin va user xem duoc canh bao
            case "UPDATE_LOW_STOCK_THRESHOLD"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> tData=(Map<?,?>)req.getData();
                yield ss.updateLowStockThreshold((int)tData.get("productId"),(int)tData.get("threshold"));
            }
            case "CREATE_STOCK_CHECK"->admin?ss.createStockCheck(myId):Response.error("Khong co quyen.");
            case "UPDATE_STOCK_CHECK_ITEM"->{
                if(!admin) yield Response.error("Khong co quyen.");
                Map<?,?> iData=(Map<?,?>)req.getData();
                yield ss.updateCheckItem((int)iData.get("itemId"),(int)iData.get("actualQuantity"));
            }
            case "COMPLETE_STOCK_CHECK"->admin?ss.completeStockCheck((int)req.getData()):Response.error("Khong co quyen.");
            case "GET_STOCK_CHECK"->admin?ss.getStockCheckById((int)req.getData()):Response.error("Khong co quyen.");
            case "GET_ALL_STOCK_CHECKS"->admin?ss.getAllStockChecks():Response.error("Khong co quyen.");

            // ===== VOUCHER & DIEM: admin quan ly voucher, ca hai xem + doi diem =====
            case "GET_VOUCHERS"->admin?vs.getAll():Response.error("Khong co quyen.");
            case "GET_REDEEMABLE_VOUCHERS"->vs.getRedeemable(); // ca admin va user xem duoc khi tao don
            case "ADD_VOUCHER"->admin?vs.add((Voucher)req.getData()):Response.error("Khong co quyen.");
            case "UPDATE_VOUCHER"->admin?vs.update((Voucher)req.getData()):Response.error("Khong co quyen.");
            case "DELETE_VOUCHER"->admin?vs.delete((int)req.getData()):Response.error("Khong co quyen.");
            case "VALIDATE_VOUCHER"->{
                Map<?,?> vData=(Map<?,?>)req.getData();
                yield vs.validateVoucher((String)vData.get("code"),(java.math.BigDecimal)vData.get("orderAmount"));
            }
            case "REDEEM_POINTS"->{
                Map<?,?> rData=(Map<?,?>)req.getData();
                yield vs.redeemPoints((int)rData.get("customerId"),(int)rData.get("voucherId"));
            }

            default->Response.error("Action khong hop le: "+action);
        };
    }
}
