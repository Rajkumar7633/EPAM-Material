package org.example.Builder;

public class APIRequest {

    private String url;
    private String method;
    private String token;
    private int timeout;

    private APIRequest(Builder builder) {
        this.url = builder.url;
        this.method = builder.method;
        this.timeout = builder.timeout;
        this.token = builder.token;
    }

    public static class Builder {
        private String url;
        private String method;
        private String token;
        private int timeout;

        public Builder url(String url) {
            this.url = url;
            return this;
        }

        public Builder method(String method) {
            this.method = method;
            return this;
        }

        public Builder token(String token) {
            this.token = token;
            return this;
        }

        public Builder timeout(int timeout) {
            this.timeout = timeout;
            return this;
        }

        public APIRequest build() {
            return new APIRequest(this);
        }
    }
}

class APIRequestDemo {

    public static void main(String[] args) {
        APIRequest request = new APIRequest.Builder()
                .url("https://api.google.com")
                .method("GET")
                .timeout(5000)
                .build();
    }
}
