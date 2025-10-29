import java.util.*;

interface IInternalDeliveryService {
    String DeliverOrder(String orderId);
    String GetDeliveryStatus(String orderId);
    double CalculateDeliveryCost(String orderId, double weightKg, String destination);
}

class InternalDeliveryService implements IInternalDeliveryService {
    private Map<String, String> statuses = new HashMap<>();
    public String DeliverOrder(String orderId){
        statuses.put(orderId, "Delivered via Internal Service");
        return "Internal Delivery Confirmed for Order: " + orderId;
    }
    public String GetDeliveryStatus(String orderId){
        return statuses.getOrDefault(orderId,"Unknown Order");
    }
    public double CalculateDeliveryCost(String orderId, double weightKg, String destination){
        return weightKg * 2.0;
    }
}

class ExternalLogisticsServiceA {
    public int ShipItem(int itemId){
        return itemId + 1000;
    }
    public String TrackShipment(int shipmentId){
        return "Shipment " + shipmentId + " in transit (A)";
    }
    public double CostA(double weight){
        return weight * 3.5;
    }
}

class ExternalLogisticsServiceB {
    public String SendPackage(String packageInfo){
        return "PKG-" + packageInfo.hashCode();
    }
    public String CheckPackageStatus(String trackingCode){
        return "Package " + trackingCode + " delivered (B)";
    }
    public double PriceB(double w, String dest){
        return w * 1.8 + (dest.length() * 0.5);
    }
}

class ExternalLogisticsServiceC {
    public UUID Dispatch(String jsonData){
        return UUID.randomUUID();
    }
    public String Locate(UUID id){
        return "Location updated for ID: " + id;
    }
    public double Calculate(String zone, double mass){
        return mass * 4.2 + zone.length();
    }
}

class LogisticsAdapterA implements IInternalDeliveryService {
    private ExternalLogisticsServiceA service;
    private Map<String,Integer> map = new HashMap<>();
    public LogisticsAdapterA(ExternalLogisticsServiceA s){ this.service=s; }
    public String DeliverOrder(String orderId){
        try{
            int shipId = service.ShipItem(orderId.hashCode());
            map.put(orderId, shipId);
            return "Shipped via A, shipmentID=" + shipId;
        } catch(Exception e){
            return "Error A Delivery";
        }
    }
    public String GetDeliveryStatus(String orderId){
        Integer shipId = map.get(orderId);
        if(shipId==null) return "No record";
        return service.TrackShipment(shipId);
    }
    public double CalculateDeliveryCost(String orderId, double weightKg, String destination){
        return service.CostA(weightKg);
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {
    private ExternalLogisticsServiceB service;
    private Map<String,String> map = new HashMap<>();
    public LogisticsAdapterB(ExternalLogisticsServiceB s){ this.service=s; }
    public String DeliverOrder(String orderId){
        try{
            String code = service.SendPackage(orderId);
            map.put(orderId, code);
            return "Sent via B, code=" + code;
        } catch(Exception e){
            return "Error B Delivery";
        }
    }
    public String GetDeliveryStatus(String orderId){
        String code = map.get(orderId);
        if(code==null) return "No record";
        return service.CheckPackageStatus(code);
    }
    public double CalculateDeliveryCost(String orderId, double weightKg, String destination){
        return service.PriceB(weightKg, destination);
    }
}

class LogisticsAdapterC implements IInternalDeliveryService {
    private ExternalLogisticsServiceC service;
    private Map<String,UUID> map = new HashMap<>();
    public LogisticsAdapterC(ExternalLogisticsServiceC s){ this.service=s; }
    public String DeliverOrder(String orderId){
        try{
            UUID id = service.Dispatch(orderId);
            map.put(orderId, id);
            return "Sent via C, id=" + id;
        } catch(Exception e){
            return "Error C Delivery";
        }
    }
    public String GetDeliveryStatus(String orderId){
        UUID id = map.get(orderId);
        if(id==null) return "No record";
        return service.Locate(id);
    }
    public double CalculateDeliveryCost(String orderId, double weightKg, String destination){
        return service.Calculate(destination, weightKg);
    }
}

class DeliveryServiceFactory {
    public static IInternalDeliveryService Get(String type){
        switch(type.toLowerCase()){
            case "internal": return new InternalDeliveryService();
            case "a": return new LogisticsAdapterA(new ExternalLogisticsServiceA());
            case "b": return new LogisticsAdapterB(new ExternalLogisticsServiceB());
            case "c": return new LogisticsAdapterC(new ExternalLogisticsServiceC());
            default: throw new IllegalArgumentException("Unknown delivery type");
        }
    }
}

public class Main {
    public static void main(String[] args){
        IInternalDeliveryService s1 = DeliveryServiceFactory.Get("internal");
        System.out.println(s1.DeliverOrder("ORD100"));
        System.out.println(s1.GetDeliveryStatus("ORD100"));
        System.out.println("Cost: " + s1.CalculateDeliveryCost("ORD100", 4.5,"City"));

        IInternalDeliveryService s2 = DeliveryServiceFactory.Get("a");
        System.out.println(s2.DeliverOrder("ORD200"));
        System.out.println(s2.GetDeliveryStatus("ORD200"));
        System.out.println("Cost: " + s2.CalculateDeliveryCost("ORD200", 4.5,"City"));

        IInternalDeliveryService s3 = DeliveryServiceFactory.Get("b");
        System.out.println(s3.DeliverOrder("ORD300"));
        System.out.println(s3.GetDeliveryStatus("ORD300"));
        System.out.println("Cost: " + s3.CalculateDeliveryCost("ORD300", 4.5,"City"));

        IInternalDeliveryService s4 = DeliveryServiceFactory.Get("c");
        System.out.println(s4.DeliverOrder("ORD400"));
        System.out.println(s4.GetDeliveryStatus("ORD400"));
        System.out.println("Cost: " + s4.CalculateDeliveryCost("ORD400", 4.5,"ZoneX"));
    }
}
