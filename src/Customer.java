
public class Customer {
    private int customerId;
    private String name;
    private String phone;
    private String email;

    public Customer(String name, String phone, String email) {
        this.name = name;
        this.phone = phone;
        this.email = email;
    }

    public int getCustomerId()
     { return customerId; 

     }
    public void setCustomerId(int customerId) 
    { this.customerId = customerId; 

    }
    public String getName()  
    
    { return name; 

    }
    public String getPhone() 
    { return phone; 

    }
    public String getEmail() 
    { return email; 
        
    }
}
