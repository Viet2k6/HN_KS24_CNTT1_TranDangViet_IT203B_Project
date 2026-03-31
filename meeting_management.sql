drop database if exists meeting_management;
create database meeting_management;
use meeting_management;

create table users (
    user_id int auto_increment primary key,
    username varchar(50) not null unique,
    password_hash varchar(255) not null,
    full_name varchar(100) not null,
    email varchar(100),
    phone varchar(20),
    role enum('EMPLOYEE', 'SUPPORT', 'ADMIN') not null,
    status enum('ACTIVE', 'INACTIVE') default 'ACTIVE'
);

create table rooms (
    room_id int auto_increment primary key,
    room_name varchar(50) not null unique,
    capacity int not null,
    location varchar(100),
    status enum('AVAILABLE', 'UNAVAILABLE') default 'AVAILABLE'
);

create table equipments (
    equipment_id int auto_increment primary key,
    equipment_name varchar(100) not null,
    total_quantity int not null,
    available_quantity int not null,
    status enum('AVAILABLE', 'BROKEN') default 'AVAILABLE'
);

create table services (
    service_id int auto_increment primary key,
    service_name varchar(100) not null,
    price decimal(10,2) default 0
);

create table bookings (
    booking_id int auto_increment primary key,
    user_id int not null,
    room_id int not null,
    booking_date date not null,
    start_time time not null,
    end_time time not null,
    purpose varchar(255),
    status enum('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED') default 'PENDING',
    assigned_to int,
    prep_status varchar(50),
    foreign key (user_id) references users(user_id),
    foreign key (room_id) references rooms(room_id),
    foreign key (assigned_to) references users(user_id) 
);

create table booking_details (
    detail_id int auto_increment primary key,
    booking_id int not null,
    equipment_id int,
    service_id int,
    quantity int default 1,
    foreign key (booking_id) references bookings(booking_id) on delete cascade,
    foreign key (equipment_id) references equipments(equipment_id),
    foreign key (service_id) references services(service_id)
);


insert into users(username, password_hash, full_name, email, phone, role, status)
values ('admin', '$2a$10$ZqD99isSX80vAxr8.mklteYiMCm27U7G4J32m/vgISQJjWpns/UeO', 'Trần Đăng Việt', 'admin@gmail.com', '0123456789', 'ADMIN', 'ACTIVE');


