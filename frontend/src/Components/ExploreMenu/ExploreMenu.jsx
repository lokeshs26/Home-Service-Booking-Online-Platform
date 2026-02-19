import React from "react";
import "./ExploreMenu.css";
import { menu_list } from "../../assets/frontend_assets/assets.js";

const ExploreMenu = ({ category, setCategory }) => {
  console.log("Menu List:", menu_list); // Debugging: Check if images are loaded

  return (
    <div className="explore-services" id="explore-services">
      <div className="explore-services-header">
        <h1>Expert Services for Your Home</h1>
        <div className="section-divider"></div>
      </div>
      <p className="explore-services-text">
        Discover our comprehensive range of professional home services tailored to exceed your expectations.
        Each service is delivered by vetted professionals who bring expertise, reliability, and
        exceptional craftsmanship to every project.
      </p>
      <div className="explore-services-list-container">
        <div className="explore-services-list">
          {menu_list.map((item, index) => {
            return (
              <div
                onClick={() =>
                  setCategory((prev) =>
                    prev === item.menu_name ? "All" : item.menu_name
                  )
                }
                key={index}
                className={`explore-services-list-item ${category === item.menu_name ? "active-item" : ""}`}
              >
                <div className="service-icon-container">
                  <img
                    className={category === item.menu_name ? "active" : ""}
                    src={item.menu_image}
                    alt={item.menu_name}
                    onError={(e) => {
                      console.error(`Error loading image for ${item.menu_name}:`, item.menu_image);
                      e.target.style.display = 'none'; // Hide broken image icon or show alt text clearly
                      // e.target.src = "https://via.placeholder.com/150"; // Optional: Use a placeholder
                    }}
                  />
                </div>
                <p>{item.menu_name}</p>
                {category === item.menu_name && <span className="service-selected-indicator"></span>}
              </div>
            );
          })}
        </div>
      </div>
      {/* <div className="explore-services-cta">
        <p>Can't find what you need? We offer custom solutions too!</p>
        <button className="contact-btn">Contact Us</button>
      </div> */}
      <hr />
    </div>
  );
};

export default ExploreMenu;
