import java.util.Map;

public class UrlBuildertest1 {

        // field
    private String schema = "http";
    private  String host;
    private int port;
    private  String path = "";
    private Map<String, String> queryParams;

    public  UrlBuildertest1(){
    }

    // change to fatory method
    public static UrlBuildertest1 builder(){
        return new UrlBuildertest1();
    }

    public UrlBuildertest1 https(){
        this.schema = "https";
        return this;
    }
    //set host
    public UrlBuildertest1 host(){
        this.host = host;
        return this;
    }
    // set port
    public UrlBuildertest1 port(){
        this.port = port;
        return  this;

    }

    public UrlBuildertest1 path(String path){
        if(path != null && !path.startsWith("/")){
            this.path = "/" + path;
        }
        else{
            this.path = path;
        }
        return this;
    }
    // set Query parameters
    public  UrlBuildertest1 queryParams(Map<String, String> queryParams){
        this.queryParams = queryParams;
        return  this;
    }

    // main function
    public String Build() {
        if (host == null || host.isEmpty()) {
            throw new IllegalArgumentException("Host must be provided");
        }
        StringBuilder sb1 = new StringBuilder();
// schema
        sb1.append(schema).append("://");
        sb1.append(host);
        // host
        sb1.append(":").append(port);

        if(path != null) sb1.append(path);

        if(queryParams != null && !queryParams.isEmpty()){
            sb1.append("?");
            StringBuilder sb = new StringBuilder("&");
            for(Map.Entry<String, String >entry : queryParams.entrySet()){
                sb.append(entry.getKey() + "=" + entry.getValue());

            }
            sb1.append(sb.toString());

        }
        return sb1.toString();

    }
}