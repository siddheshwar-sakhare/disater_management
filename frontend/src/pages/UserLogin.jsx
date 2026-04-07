import React, { useEffect } from 'react';
import { useSearchParams, useNavigate } from 'react-router-dom';

const UserLogin = () => {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();

  useEffect(() => {
    if (searchParams.get("success") === "true") {
      alert("Registration successful!");
    }
  }, [searchParams]);

  return (
    <div className="min-h-screen flex items-center justify-center bg-gray-100">
      <div className="bg-white p-8 rounded-lg shadow-md w-96 text-center">
        <h1 className="text-2xl font-bold mb-6 text-gray-800">Login</h1>
        
        <div className="flex flex-col space-y-4">
          <a
            href="http://localhost:7000/oauth2/authorization/google"
            className="flex items-center justify-center space-x-2 bg-white border border-gray-300 rounded hover:bg-gray-50 py-2 px-4 transition"
          >
            <span className="font-semibold text-gray-700">Login with Google</span>
          </a>
          
          <a
            href="http://localhost:7000/oauth2/authorization/github"
            className="flex items-center justify-center space-x-2 bg-gray-900 border border-gray-900 rounded hover:bg-gray-800 py-2 px-4 transition"
          >
            <span className="font-semibold text-white">Login with GitHub</span>
          </a>
        </div>
        
        <div className="mt-8 pt-6 border-t border-gray-200">
          <button
            onClick={() => navigate('/admin-login')}
            className="text-sm font-medium text-blue-600 hover:text-blue-500 hover:underline"
          >
            Login as Admin!!
          </button>
        </div>
      </div>
    </div>
  );
};

export default UserLogin;
