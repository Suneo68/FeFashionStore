package com.example.fashionstoreapp.Activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView; // import các thành phần UI, Intent, logging và các thành phần khác
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.fashionstoreapp.Model.Address;
import com.example.fashionstoreapp.Model.User;
import com.example.fashionstoreapp.R;
import com.example.fashionstoreapp.Retrofit.UserAPI;
import com.example.fashionstoreapp.Somethings.ObjectSharedPreferences;
import com.google.android.gms.auth.api.signin.GoogleSignIn; // import các thành phần liên quan đến Google Sign-In
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response; // gọi API bất đôồng bộ

public class LoginActivity extends AppCompatActivity {

    EditText etPassword, etUserName; // khai báo các thành phần UI
    Button btnLogin;// nút đăng nhập
    TextView tvRegister, tvForgotPassword, tvAdmin;// đăng ký, quên mật khẩu, quản trị viên
    User user = new User();// đối tượng người dùng
    ProgressBar progressBar;// thanh tiến trình
    ConstraintLayout clGoogle;  // bố cục cho đăng nhập Google

    GoogleSignInOptions googleSignInOptions;// tùy chọn đăng nhập Google
    GoogleSignInClient googleSignInClient;//   khách hàng đăng nhập Google


    @Override
    protected void onCreate(Bundle savedInstanceState) {// phương thức khởi tạo
        super.onCreate(savedInstanceState);// gọi phương thức khởi tạo của lớp cha
        setContentView(R.layout.activity_login);
        anhXa(); // ánh xạ các thành phần UI với mã Java
//        progressBar.setVisibility(View.VISIBLE);
        btnLoginClick();// xử lý sự kiện nút đăng nhập
        tvRegisterClick();// xử lý sự kiện đăng ký
        tvForgotPasswordClick();// xử lý sự kiện quên mật khẩu
        googleSignInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build();// cấu hình tùy chọn đăng nhập Google để yêu cầu email người dùng
        googleSignInClient = GoogleSignIn.getClient(this, googleSignInOptions);// tạo một khách hàng đăng nhập Google với các tùy chọn đã cấu hình

        GoogleSignInAccount acct = GoogleSignIn.getLastSignedInAccount(this);// kiểm tra xem đã có tài khoản Google nào đăng nhập trước đó chưa
        if(acct!=null){//  nếu có tài khoản đã đăng nhập
            navigateToSecondActivity();// chuyển hướng người dùng đến hoạt động tiếp theo
        }
        clGoogleClick();// xử lý sự kiện đăng nhập Google
        tvAdminClick();// xử lý sự kiện quản trị viên
    }

    private void tvAdminClick() {// xử lý sự kiện quản trị viên
        tvAdmin.setOnClickListener(v -> {// khi người dùng nhấp vào văn bản quản trị viên
            startActivity(new Intent(LoginActivity.this, AdminActivity.class));// chuyển hướng người dùng đến hoạt động quản trị viên
        });
    }

    private void clGoogleClick() {// xử lý sự kiện đăng nhập Google
        clGoogle.setOnClickListener(v -> {// khi người dùng nhấp vào bố cục đăng nhập Google
            Intent signInIntent = googleSignInClient.getSignInIntent();// tạo một Intent để bắt đầu quy trình đăng nhập Google
            startActivityForResult(signInIntent,1000);// bắt đầu hoạt động đăng nhập Google và chờ kết quả với mã yêu cầu 1000
        });
    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode,Intent data) {// xử lý kết quả từ hoạt động đăng nhập Google
        super.onActivityResult(requestCode, resultCode, data);// gọi phương thức của lớp cha để xử lý các kết quả khác
        if(requestCode == 1000){// kiểm tra xem mã yêu cầu có khớp với mã đăng nhập Google không
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);// lấy nhiệm vụ đăng nhập Google từ Intent dữ liệu

            try {
                task.getResult(ApiException.class);// cố gắng lấy kết quả đăng nhập, nếu không thành công sẽ ném ra ngoại lệ
                navigateToSecondActivity();// nếu đăng nhập thành công, chuyển hướng người dùng đến hoạt động tiếp theo
            } catch (ApiException e) {
                Toast.makeText(getApplicationContext(), "Something went wrong", Toast.LENGTH_SHORT).show();// nếu có lỗi xảy ra trong quá trình đăng nhập, hiển thị thông báo lỗi cho người dùng
            }
        }

    }
    void navigateToSecondActivity(){// chuyển hướng người dùng đến hoạt động tiếp theo sau khi đăng nhập Google thành công
        GoogleSignInAccount acct = GoogleSignIn.getLastSignedInAccount(this);// lấy tài khoản Google đã đăng nhập gần đây
        if(acct!=null){// nếu có tài khoản đã đăng nhập
            String id = acct.getId();// lấy ID tài khoản Google
            String name = acct.getDisplayName();// lấy tên hiển thị của tài khoản Google
            String email = acct.getEmail();// lấy email của tài khoản Google
            String avatar = String.valueOf(acct.getPhotoUrl());// lấy URL ảnh đại diện của tài khoản Google
            UserAPI.userApi.LoginWitGoogle(id, name, email, avatar).enqueue(new Callback<User>() {//   gọi API đăng nhập với thông tin tài khoản Google
                @Override
                public void onResponse(Call<User> call, Response<User> response) {// xử lý phản hồi từ API
                    user = response.body();// lấy đối tượng người dùng từ phản hồi
                    if (user!=null){// nếu đối tượng người dùng không null, tức là đăng nhập thành công
                        Toast.makeText(LoginActivity.this,"Login Successfully", Toast.LENGTH_LONG).show();// hiển thị thông báo đăng nhập thành công
                        ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "User", "MODE_PRIVATE", user);
                        if(user.getAddress()!=null && user.getPhone_Number()!=null){// nếu người dùng có địa chỉ và số điện thoại
                            Address address = new Address(user.getUser_Name(), user.getPhone_Number(), user.getAddress());// tạo đối tượng địa chỉ
                            ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "address", "MODE_PRIVATE", address);// lưu đối tượng địa chỉ vào SharedPreferences
                        }

                        Intent intent= new Intent(LoginActivity.this, MainActivity.class);// tạo Intent để chuyển hướng đến MainActivity
                        intent.putExtra("object", user);// thêm đối tượng người dùng vào Intent
                        startActivity(intent);// bắt đầu MainActivity
                        finish();
                    }
                    else{
                        Toast.makeText(LoginActivity.this,"Incorrect UserName or Password", Toast.LENGTH_LONG).show();// nếu đối tượng người dùng null, hiển thị thông báo lỗi đăng nhập
                    }
                }

                @Override
                public void onFailure(Call<User> call, Throwable t) {

                }
            });
        }
    }

    private void tvForgotPasswordClick() {
        tvForgotPassword.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, ForgotPasswordActivity.class));
        });

    }

    private void tvRegisterClick() {
        tvRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, SignUpActivity.class));
            }
        });
    }

    private void btnLoginClick() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Login();
            }
        });
    }

    private void Login() {
        etPassword = findViewById(R.id.etPassword);
        etUserName = findViewById(R.id.etUserName);
        if (TextUtils.isEmpty(etUserName.getText().toString())){
            etUserName.setError("Please enter your username");
            etUserName.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(etPassword.getText().toString())){
            etPassword.setError("Please enter your password");
            etPassword.requestFocus();
            return;
        }
        String username = etUserName.getText().toString();
        String password = etPassword.getText().toString();
//        Log.e("ffff", "1======"+username);
//        Log.e("ffff", "2======"+password);
        UserAPI.userApi.Login(username,password).enqueue(new retrofit2.Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {// xử lý phản hồi từ API
//                        User user = new User();
//                        user.setUser_Name("dmm");
                user = response.body();// lấy đối tượng người dùng từ phản hồi
                if (user!=null){
                    Toast.makeText(LoginActivity.this,"Login Successfully", Toast.LENGTH_LONG).show();
//                    Log.e("ffff", user.toString());
                    ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "User", "MODE_PRIVATE", user);
                    if(user.getAddress()!=null && user.getPhone_Number()!=null){
                        Address address = new Address(user.getUser_Name(), user.getPhone_Number(), user.getAddress());
                        ObjectSharedPreferences.saveObjectToSharedPreference(LoginActivity.this, "address", "MODE_PRIVATE", address);
                    }

                    Intent intent= new Intent(LoginActivity.this, MainActivity.class);
                    intent.putExtra("object", user);
                    startActivity(intent);
                    finish();
                }
                else{
                    Toast.makeText(LoginActivity.this,"Incorrect UserName or Password", Toast.LENGTH_LONG).show();
                }
                Log.e("ffff", "Đăng nhập thành công");
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(LoginActivity.this,"Failed to connect, try again later", Toast.LENGTH_LONG).show();
                Log.e("ffff", "Kết nối API Login thất bại");
                Log.e("TAG", t.toString());
            }
        });
    }

    private void anhXa() {
        btnLogin = findViewById(R.id.btnSignUp);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        progressBar = findViewById(R.id.progressBar);
        clGoogle = findViewById(R.id.clGoogle);
        tvAdmin = findViewById(R.id.tvAdmin);
    }
}
