package com.sankuai.sailortrade.address.dao.domain;

import java.util.ArrayList;
import java.util.List;

public class UserAddressExample {
    protected String orderByClause;

    protected boolean distinct;

    protected List<Criteria> oredCriteria;

    public UserAddressExample() {
        oredCriteria = new ArrayList<>();
    }

    public void setOrderByClause(String orderByClause) {
        this.orderByClause = orderByClause;
    }

    public String getOrderByClause() {
        return orderByClause;
    }

    public void setDistinct(boolean distinct) {
        this.distinct = distinct;
    }

    public boolean isDistinct() {
        return distinct;
    }

    public List<Criteria> getOredCriteria() {
        return oredCriteria;
    }

    public void or(Criteria criteria) {
        oredCriteria.add(criteria);
    }

    public Criteria or() {
        Criteria criteria = createCriteriaInternal();
        oredCriteria.add(criteria);
        return criteria;
    }

    public Criteria createCriteria() {
        Criteria criteria = createCriteriaInternal();
        if (oredCriteria.size() == 0) {
            oredCriteria.add(criteria);
        }
        return criteria;
    }

    protected Criteria createCriteriaInternal() {
        Criteria criteria = new Criteria();
        return criteria;
    }

    public void clear() {
        oredCriteria.clear();
        orderByClause = null;
        distinct = false;
    }

    protected abstract static class GeneratedCriteria {
        protected List<Criterion> criteria;

        protected GeneratedCriteria() {
            super();
            criteria = new ArrayList<>();
        }

        public boolean isValid() {
            return criteria.size() > 0;
        }

        public List<Criterion> getAllCriteria() {
            return criteria;
        }

        public List<Criterion> getCriteria() {
            return criteria;
        }

        protected void addCriterion(String condition) {
            if (condition == null) {
                throw new RuntimeException("Value for condition cannot be null");
            }
            criteria.add(new Criterion(condition));
        }

        protected void addCriterion(String condition, Object value, String property) {
            if (value == null) {
                throw new RuntimeException("Value for " + property + " cannot be null");
            }
            criteria.add(new Criterion(condition, value));
        }

        protected void addCriterion(String condition, Object value1, Object value2, String property) {
            if (value1 == null || value2 == null) {
                throw new RuntimeException("Between values for " + property + " cannot be null");
            }
            criteria.add(new Criterion(condition, value1, value2));
        }

        public Criteria andIdIsNull() {
            addCriterion("id is null");
            return (Criteria) this;
        }

        public Criteria andIdIsNotNull() {
            addCriterion("id is not null");
            return (Criteria) this;
        }

        public Criteria andIdEqualTo(Long value) {
            addCriterion("id =", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdNotEqualTo(Long value) {
            addCriterion("id <>", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdGreaterThan(Long value) {
            addCriterion("id >", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdGreaterThanOrEqualTo(Long value) {
            addCriterion("id >=", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdLessThan(Long value) {
            addCriterion("id <", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdLessThanOrEqualTo(Long value) {
            addCriterion("id <=", value, "id");
            return (Criteria) this;
        }

        public Criteria andIdIn(List<Long> values) {
            addCriterion("id in", values, "id");
            return (Criteria) this;
        }

        public Criteria andIdNotIn(List<Long> values) {
            addCriterion("id not in", values, "id");
            return (Criteria) this;
        }

        public Criteria andIdBetween(Long value1, Long value2) {
            addCriterion("id between", value1, value2, "id");
            return (Criteria) this;
        }

        public Criteria andIdNotBetween(Long value1, Long value2) {
            addCriterion("id not between", value1, value2, "id");
            return (Criteria) this;
        }

        public Criteria andUserIdIsNull() {
            addCriterion("user_id is null");
            return (Criteria) this;
        }

        public Criteria andUserIdIsNotNull() {
            addCriterion("user_id is not null");
            return (Criteria) this;
        }

        public Criteria andUserIdEqualTo(Long value) {
            addCriterion("user_id =", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdNotEqualTo(Long value) {
            addCriterion("user_id <>", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdGreaterThan(Long value) {
            addCriterion("user_id >", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdGreaterThanOrEqualTo(Long value) {
            addCriterion("user_id >=", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdLessThan(Long value) {
            addCriterion("user_id <", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdLessThanOrEqualTo(Long value) {
            addCriterion("user_id <=", value, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdIn(List<Long> values) {
            addCriterion("user_id in", values, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdNotIn(List<Long> values) {
            addCriterion("user_id not in", values, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdBetween(Long value1, Long value2) {
            addCriterion("user_id between", value1, value2, "userId");
            return (Criteria) this;
        }

        public Criteria andUserIdNotBetween(Long value1, Long value2) {
            addCriterion("user_id not between", value1, value2, "userId");
            return (Criteria) this;
        }

        public Criteria andNameIsNull() {
            addCriterion("name is null");
            return (Criteria) this;
        }

        public Criteria andNameIsNotNull() {
            addCriterion("name is not null");
            return (Criteria) this;
        }

        public Criteria andNameEqualTo(String value) {
            addCriterion("name =", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameNotEqualTo(String value) {
            addCriterion("name <>", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameGreaterThan(String value) {
            addCriterion("name >", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameGreaterThanOrEqualTo(String value) {
            addCriterion("name >=", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameLessThan(String value) {
            addCriterion("name <", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameLessThanOrEqualTo(String value) {
            addCriterion("name <=", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameLike(String value) {
            addCriterion("name like", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameNotLike(String value) {
            addCriterion("name not like", value, "name");
            return (Criteria) this;
        }

        public Criteria andNameIn(List<String> values) {
            addCriterion("name in", values, "name");
            return (Criteria) this;
        }

        public Criteria andNameNotIn(List<String> values) {
            addCriterion("name not in", values, "name");
            return (Criteria) this;
        }

        public Criteria andNameBetween(String value1, String value2) {
            addCriterion("name between", value1, value2, "name");
            return (Criteria) this;
        }

        public Criteria andNameNotBetween(String value1, String value2) {
            addCriterion("name not between", value1, value2, "name");
            return (Criteria) this;
        }

        public Criteria andGenderIdIsNull() {
            addCriterion("gender_id is null");
            return (Criteria) this;
        }

        public Criteria andGenderIdIsNotNull() {
            addCriterion("gender_id is not null");
            return (Criteria) this;
        }

        public Criteria andGenderIdEqualTo(Byte value) {
            addCriterion("gender_id =", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdNotEqualTo(Byte value) {
            addCriterion("gender_id <>", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdGreaterThan(Byte value) {
            addCriterion("gender_id >", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdGreaterThanOrEqualTo(Byte value) {
            addCriterion("gender_id >=", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdLessThan(Byte value) {
            addCriterion("gender_id <", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdLessThanOrEqualTo(Byte value) {
            addCriterion("gender_id <=", value, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdIn(List<Byte> values) {
            addCriterion("gender_id in", values, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdNotIn(List<Byte> values) {
            addCriterion("gender_id not in", values, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdBetween(Byte value1, Byte value2) {
            addCriterion("gender_id between", value1, value2, "genderId");
            return (Criteria) this;
        }

        public Criteria andGenderIdNotBetween(Byte value1, Byte value2) {
            addCriterion("gender_id not between", value1, value2, "genderId");
            return (Criteria) this;
        }

        public Criteria andInterCodeIsNull() {
            addCriterion("inter_code is null");
            return (Criteria) this;
        }

        public Criteria andInterCodeIsNotNull() {
            addCriterion("inter_code is not null");
            return (Criteria) this;
        }

        public Criteria andInterCodeEqualTo(String value) {
            addCriterion("inter_code =", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeNotEqualTo(String value) {
            addCriterion("inter_code <>", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeGreaterThan(String value) {
            addCriterion("inter_code >", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeGreaterThanOrEqualTo(String value) {
            addCriterion("inter_code >=", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeLessThan(String value) {
            addCriterion("inter_code <", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeLessThanOrEqualTo(String value) {
            addCriterion("inter_code <=", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeLike(String value) {
            addCriterion("inter_code like", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeNotLike(String value) {
            addCriterion("inter_code not like", value, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeIn(List<String> values) {
            addCriterion("inter_code in", values, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeNotIn(List<String> values) {
            addCriterion("inter_code not in", values, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeBetween(String value1, String value2) {
            addCriterion("inter_code between", value1, value2, "interCode");
            return (Criteria) this;
        }

        public Criteria andInterCodeNotBetween(String value1, String value2) {
            addCriterion("inter_code not between", value1, value2, "interCode");
            return (Criteria) this;
        }

        public Criteria andPhoneIsNull() {
            addCriterion("phone is null");
            return (Criteria) this;
        }

        public Criteria andPhoneIsNotNull() {
            addCriterion("phone is not null");
            return (Criteria) this;
        }

        public Criteria andPhoneEqualTo(String value) {
            addCriterion("phone =", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneNotEqualTo(String value) {
            addCriterion("phone <>", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneGreaterThan(String value) {
            addCriterion("phone >", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneGreaterThanOrEqualTo(String value) {
            addCriterion("phone >=", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneLessThan(String value) {
            addCriterion("phone <", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneLessThanOrEqualTo(String value) {
            addCriterion("phone <=", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneLike(String value) {
            addCriterion("phone like", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneNotLike(String value) {
            addCriterion("phone not like", value, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneIn(List<String> values) {
            addCriterion("phone in", values, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneNotIn(List<String> values) {
            addCriterion("phone not in", values, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneBetween(String value1, String value2) {
            addCriterion("phone between", value1, value2, "phone");
            return (Criteria) this;
        }

        public Criteria andPhoneNotBetween(String value1, String value2) {
            addCriterion("phone not between", value1, value2, "phone");
            return (Criteria) this;
        }

        public Criteria andAddressNameIsNull() {
            addCriterion("address_name is null");
            return (Criteria) this;
        }

        public Criteria andAddressNameIsNotNull() {
            addCriterion("address_name is not null");
            return (Criteria) this;
        }

        public Criteria andAddressNameEqualTo(String value) {
            addCriterion("address_name =", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameNotEqualTo(String value) {
            addCriterion("address_name <>", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameGreaterThan(String value) {
            addCriterion("address_name >", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameGreaterThanOrEqualTo(String value) {
            addCriterion("address_name >=", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameLessThan(String value) {
            addCriterion("address_name <", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameLessThanOrEqualTo(String value) {
            addCriterion("address_name <=", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameLike(String value) {
            addCriterion("address_name like", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameNotLike(String value) {
            addCriterion("address_name not like", value, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameIn(List<String> values) {
            addCriterion("address_name in", values, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameNotIn(List<String> values) {
            addCriterion("address_name not in", values, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameBetween(String value1, String value2) {
            addCriterion("address_name between", value1, value2, "addressName");
            return (Criteria) this;
        }

        public Criteria andAddressNameNotBetween(String value1, String value2) {
            addCriterion("address_name not between", value1, value2, "addressName");
            return (Criteria) this;
        }

        public Criteria andHouseNumberIsNull() {
            addCriterion("house_number is null");
            return (Criteria) this;
        }

        public Criteria andHouseNumberIsNotNull() {
            addCriterion("house_number is not null");
            return (Criteria) this;
        }

        public Criteria andHouseNumberEqualTo(String value) {
            addCriterion("house_number =", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberNotEqualTo(String value) {
            addCriterion("house_number <>", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberGreaterThan(String value) {
            addCriterion("house_number >", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberGreaterThanOrEqualTo(String value) {
            addCriterion("house_number >=", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberLessThan(String value) {
            addCriterion("house_number <", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberLessThanOrEqualTo(String value) {
            addCriterion("house_number <=", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberLike(String value) {
            addCriterion("house_number like", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberNotLike(String value) {
            addCriterion("house_number not like", value, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberIn(List<String> values) {
            addCriterion("house_number in", values, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberNotIn(List<String> values) {
            addCriterion("house_number not in", values, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberBetween(String value1, String value2) {
            addCriterion("house_number between", value1, value2, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andHouseNumberNotBetween(String value1, String value2) {
            addCriterion("house_number not between", value1, value2, "houseNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberIsNull() {
            addCriterion("unit_number is null");
            return (Criteria) this;
        }

        public Criteria andUnitNumberIsNotNull() {
            addCriterion("unit_number is not null");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEqualTo(String value) {
            addCriterion("unit_number =", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberNotEqualTo(String value) {
            addCriterion("unit_number <>", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberGreaterThan(String value) {
            addCriterion("unit_number >", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberGreaterThanOrEqualTo(String value) {
            addCriterion("unit_number >=", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberLessThan(String value) {
            addCriterion("unit_number <", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberLessThanOrEqualTo(String value) {
            addCriterion("unit_number <=", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberLike(String value) {
            addCriterion("unit_number like", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberNotLike(String value) {
            addCriterion("unit_number not like", value, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberIn(List<String> values) {
            addCriterion("unit_number in", values, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberNotIn(List<String> values) {
            addCriterion("unit_number not in", values, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberBetween(String value1, String value2) {
            addCriterion("unit_number between", value1, value2, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andUnitNumberNotBetween(String value1, String value2) {
            addCriterion("unit_number not between", value1, value2, "unitNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberIsNull() {
            addCriterion("building_number is null");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberIsNotNull() {
            addCriterion("building_number is not null");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEqualTo(String value) {
            addCriterion("building_number =", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberNotEqualTo(String value) {
            addCriterion("building_number <>", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberGreaterThan(String value) {
            addCriterion("building_number >", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberGreaterThanOrEqualTo(String value) {
            addCriterion("building_number >=", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberLessThan(String value) {
            addCriterion("building_number <", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberLessThanOrEqualTo(String value) {
            addCriterion("building_number <=", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberLike(String value) {
            addCriterion("building_number like", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberNotLike(String value) {
            addCriterion("building_number not like", value, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberIn(List<String> values) {
            addCriterion("building_number in", values, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberNotIn(List<String> values) {
            addCriterion("building_number not in", values, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberBetween(String value1, String value2) {
            addCriterion("building_number between", value1, value2, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberNotBetween(String value1, String value2) {
            addCriterion("building_number not between", value1, value2, "buildingNumber");
            return (Criteria) this;
        }

        public Criteria andAddressLocationIsNull() {
            addCriterion("address_location is null");
            return (Criteria) this;
        }

        public Criteria andAddressLocationIsNotNull() {
            addCriterion("address_location is not null");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEqualTo(String value) {
            addCriterion("address_location =", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationNotEqualTo(String value) {
            addCriterion("address_location <>", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationGreaterThan(String value) {
            addCriterion("address_location >", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationGreaterThanOrEqualTo(String value) {
            addCriterion("address_location >=", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationLessThan(String value) {
            addCriterion("address_location <", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationLessThanOrEqualTo(String value) {
            addCriterion("address_location <=", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationLike(String value) {
            addCriterion("address_location like", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationNotLike(String value) {
            addCriterion("address_location not like", value, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationIn(List<String> values) {
            addCriterion("address_location in", values, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationNotIn(List<String> values) {
            addCriterion("address_location not in", values, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationBetween(String value1, String value2) {
            addCriterion("address_location between", value1, value2, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andAddressLocationNotBetween(String value1, String value2) {
            addCriterion("address_location not between", value1, value2, "addressLocation");
            return (Criteria) this;
        }

        public Criteria andLatitudeIsNull() {
            addCriterion("latitude is null");
            return (Criteria) this;
        }

        public Criteria andLatitudeIsNotNull() {
            addCriterion("latitude is not null");
            return (Criteria) this;
        }

        public Criteria andLatitudeEqualTo(String value) {
            addCriterion("latitude =", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeNotEqualTo(String value) {
            addCriterion("latitude <>", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeGreaterThan(String value) {
            addCriterion("latitude >", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeGreaterThanOrEqualTo(String value) {
            addCriterion("latitude >=", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeLessThan(String value) {
            addCriterion("latitude <", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeLessThanOrEqualTo(String value) {
            addCriterion("latitude <=", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeLike(String value) {
            addCriterion("latitude like", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeNotLike(String value) {
            addCriterion("latitude not like", value, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeIn(List<String> values) {
            addCriterion("latitude in", values, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeNotIn(List<String> values) {
            addCriterion("latitude not in", values, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeBetween(String value1, String value2) {
            addCriterion("latitude between", value1, value2, "latitude");
            return (Criteria) this;
        }

        public Criteria andLatitudeNotBetween(String value1, String value2) {
            addCriterion("latitude not between", value1, value2, "latitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeIsNull() {
            addCriterion("longitude is null");
            return (Criteria) this;
        }

        public Criteria andLongitudeIsNotNull() {
            addCriterion("longitude is not null");
            return (Criteria) this;
        }

        public Criteria andLongitudeEqualTo(String value) {
            addCriterion("longitude =", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeNotEqualTo(String value) {
            addCriterion("longitude <>", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeGreaterThan(String value) {
            addCriterion("longitude >", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeGreaterThanOrEqualTo(String value) {
            addCriterion("longitude >=", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeLessThan(String value) {
            addCriterion("longitude <", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeLessThanOrEqualTo(String value) {
            addCriterion("longitude <=", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeLike(String value) {
            addCriterion("longitude like", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeNotLike(String value) {
            addCriterion("longitude not like", value, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeIn(List<String> values) {
            addCriterion("longitude in", values, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeNotIn(List<String> values) {
            addCriterion("longitude not in", values, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeBetween(String value1, String value2) {
            addCriterion("longitude between", value1, value2, "longitude");
            return (Criteria) this;
        }

        public Criteria andLongitudeNotBetween(String value1, String value2) {
            addCriterion("longitude not between", value1, value2, "longitude");
            return (Criteria) this;
        }

        public Criteria andAddressSourceIsNull() {
            addCriterion("address_source is null");
            return (Criteria) this;
        }

        public Criteria andAddressSourceIsNotNull() {
            addCriterion("address_source is not null");
            return (Criteria) this;
        }

        public Criteria andAddressSourceEqualTo(Integer value) {
            addCriterion("address_source =", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceNotEqualTo(Integer value) {
            addCriterion("address_source <>", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceGreaterThan(Integer value) {
            addCriterion("address_source >", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceGreaterThanOrEqualTo(Integer value) {
            addCriterion("address_source >=", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceLessThan(Integer value) {
            addCriterion("address_source <", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceLessThanOrEqualTo(Integer value) {
            addCriterion("address_source <=", value, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceIn(List<Integer> values) {
            addCriterion("address_source in", values, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceNotIn(List<Integer> values) {
            addCriterion("address_source not in", values, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceBetween(Integer value1, Integer value2) {
            addCriterion("address_source between", value1, value2, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAddressSourceNotBetween(Integer value1, Integer value2) {
            addCriterion("address_source not between", value1, value2, "addressSource");
            return (Criteria) this;
        }

        public Criteria andAdminListIsNull() {
            addCriterion("admin_list is null");
            return (Criteria) this;
        }

        public Criteria andAdminListIsNotNull() {
            addCriterion("admin_list is not null");
            return (Criteria) this;
        }

        public Criteria andAdminListEqualTo(String value) {
            addCriterion("admin_list =", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListNotEqualTo(String value) {
            addCriterion("admin_list <>", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListGreaterThan(String value) {
            addCriterion("admin_list >", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListGreaterThanOrEqualTo(String value) {
            addCriterion("admin_list >=", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListLessThan(String value) {
            addCriterion("admin_list <", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListLessThanOrEqualTo(String value) {
            addCriterion("admin_list <=", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListLike(String value) {
            addCriterion("admin_list like", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListNotLike(String value) {
            addCriterion("admin_list not like", value, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListIn(List<String> values) {
            addCriterion("admin_list in", values, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListNotIn(List<String> values) {
            addCriterion("admin_list not in", values, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListBetween(String value1, String value2) {
            addCriterion("admin_list between", value1, value2, "adminList");
            return (Criteria) this;
        }

        public Criteria andAdminListNotBetween(String value1, String value2) {
            addCriterion("admin_list not between", value1, value2, "adminList");
            return (Criteria) this;
        }

        public Criteria andInternationalIsNull() {
            addCriterion("international is null");
            return (Criteria) this;
        }

        public Criteria andInternationalIsNotNull() {
            addCriterion("international is not null");
            return (Criteria) this;
        }

        public Criteria andInternationalEqualTo(String value) {
            addCriterion("international =", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalNotEqualTo(String value) {
            addCriterion("international <>", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalGreaterThan(String value) {
            addCriterion("international >", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalGreaterThanOrEqualTo(String value) {
            addCriterion("international >=", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalLessThan(String value) {
            addCriterion("international <", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalLessThanOrEqualTo(String value) {
            addCriterion("international <=", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalLike(String value) {
            addCriterion("international like", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalNotLike(String value) {
            addCriterion("international not like", value, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalIn(List<String> values) {
            addCriterion("international in", values, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalNotIn(List<String> values) {
            addCriterion("international not in", values, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalBetween(String value1, String value2) {
            addCriterion("international between", value1, value2, "international");
            return (Criteria) this;
        }

        public Criteria andInternationalNotBetween(String value1, String value2) {
            addCriterion("international not between", value1, value2, "international");
            return (Criteria) this;
        }

        public Criteria andExtraIsNull() {
            addCriterion("extra is null");
            return (Criteria) this;
        }

        public Criteria andExtraIsNotNull() {
            addCriterion("extra is not null");
            return (Criteria) this;
        }

        public Criteria andExtraEqualTo(String value) {
            addCriterion("extra =", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraNotEqualTo(String value) {
            addCriterion("extra <>", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraGreaterThan(String value) {
            addCriterion("extra >", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraGreaterThanOrEqualTo(String value) {
            addCriterion("extra >=", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraLessThan(String value) {
            addCriterion("extra <", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraLessThanOrEqualTo(String value) {
            addCriterion("extra <=", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraLike(String value) {
            addCriterion("extra like", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraNotLike(String value) {
            addCriterion("extra not like", value, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraIn(List<String> values) {
            addCriterion("extra in", values, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraNotIn(List<String> values) {
            addCriterion("extra not in", values, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraBetween(String value1, String value2) {
            addCriterion("extra between", value1, value2, "extra");
            return (Criteria) this;
        }

        public Criteria andExtraNotBetween(String value1, String value2) {
            addCriterion("extra not between", value1, value2, "extra");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeIsNull() {
            addCriterion("last_use_time is null");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeIsNotNull() {
            addCriterion("last_use_time is not null");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeEqualTo(Long value) {
            addCriterion("last_use_time =", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeNotEqualTo(Long value) {
            addCriterion("last_use_time <>", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeGreaterThan(Long value) {
            addCriterion("last_use_time >", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeGreaterThanOrEqualTo(Long value) {
            addCriterion("last_use_time >=", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeLessThan(Long value) {
            addCriterion("last_use_time <", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeLessThanOrEqualTo(Long value) {
            addCriterion("last_use_time <=", value, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeIn(List<Long> values) {
            addCriterion("last_use_time in", values, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeNotIn(List<Long> values) {
            addCriterion("last_use_time not in", values, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeBetween(Long value1, Long value2) {
            addCriterion("last_use_time between", value1, value2, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andLastUseTimeNotBetween(Long value1, Long value2) {
            addCriterion("last_use_time not between", value1, value2, "lastUseTime");
            return (Criteria) this;
        }

        public Criteria andCtimeIsNull() {
            addCriterion("ctime is null");
            return (Criteria) this;
        }

        public Criteria andCtimeIsNotNull() {
            addCriterion("ctime is not null");
            return (Criteria) this;
        }

        public Criteria andCtimeEqualTo(Long value) {
            addCriterion("ctime =", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeNotEqualTo(Long value) {
            addCriterion("ctime <>", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeGreaterThan(Long value) {
            addCriterion("ctime >", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeGreaterThanOrEqualTo(Long value) {
            addCriterion("ctime >=", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeLessThan(Long value) {
            addCriterion("ctime <", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeLessThanOrEqualTo(Long value) {
            addCriterion("ctime <=", value, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeIn(List<Long> values) {
            addCriterion("ctime in", values, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeNotIn(List<Long> values) {
            addCriterion("ctime not in", values, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeBetween(Long value1, Long value2) {
            addCriterion("ctime between", value1, value2, "ctime");
            return (Criteria) this;
        }

        public Criteria andCtimeNotBetween(Long value1, Long value2) {
            addCriterion("ctime not between", value1, value2, "ctime");
            return (Criteria) this;
        }

        public Criteria andUtimeIsNull() {
            addCriterion("utime is null");
            return (Criteria) this;
        }

        public Criteria andUtimeIsNotNull() {
            addCriterion("utime is not null");
            return (Criteria) this;
        }

        public Criteria andUtimeEqualTo(Long value) {
            addCriterion("utime =", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeNotEqualTo(Long value) {
            addCriterion("utime <>", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeGreaterThan(Long value) {
            addCriterion("utime >", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeGreaterThanOrEqualTo(Long value) {
            addCriterion("utime >=", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeLessThan(Long value) {
            addCriterion("utime <", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeLessThanOrEqualTo(Long value) {
            addCriterion("utime <=", value, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeIn(List<Long> values) {
            addCriterion("utime in", values, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeNotIn(List<Long> values) {
            addCriterion("utime not in", values, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeBetween(Long value1, Long value2) {
            addCriterion("utime between", value1, value2, "utime");
            return (Criteria) this;
        }

        public Criteria andUtimeNotBetween(Long value1, Long value2) {
            addCriterion("utime not between", value1, value2, "utime");
            return (Criteria) this;
        }

        public Criteria andValidIsNull() {
            addCriterion("valid is null");
            return (Criteria) this;
        }

        public Criteria andValidIsNotNull() {
            addCriterion("valid is not null");
            return (Criteria) this;
        }

        public Criteria andValidEqualTo(Boolean value) {
            addCriterion("valid =", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidNotEqualTo(Boolean value) {
            addCriterion("valid <>", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidGreaterThan(Boolean value) {
            addCriterion("valid >", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidGreaterThanOrEqualTo(Boolean value) {
            addCriterion("valid >=", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidLessThan(Boolean value) {
            addCriterion("valid <", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidLessThanOrEqualTo(Boolean value) {
            addCriterion("valid <=", value, "valid");
            return (Criteria) this;
        }

        public Criteria andValidIn(List<Boolean> values) {
            addCriterion("valid in", values, "valid");
            return (Criteria) this;
        }

        public Criteria andValidNotIn(List<Boolean> values) {
            addCriterion("valid not in", values, "valid");
            return (Criteria) this;
        }

        public Criteria andValidBetween(Boolean value1, Boolean value2) {
            addCriterion("valid between", value1, value2, "valid");
            return (Criteria) this;
        }

        public Criteria andValidNotBetween(Boolean value1, Boolean value2) {
            addCriterion("valid not between", value1, value2, "valid");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenIsNull() {
            addCriterion("phone_token is null");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenIsNotNull() {
            addCriterion("phone_token is not null");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenEqualTo(String value) {
            addCriterion("phone_token =", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenNotEqualTo(String value) {
            addCriterion("phone_token <>", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenGreaterThan(String value) {
            addCriterion("phone_token >", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenGreaterThanOrEqualTo(String value) {
            addCriterion("phone_token >=", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenLessThan(String value) {
            addCriterion("phone_token <", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenLessThanOrEqualTo(String value) {
            addCriterion("phone_token <=", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenLike(String value) {
            addCriterion("phone_token like", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenNotLike(String value) {
            addCriterion("phone_token not like", value, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenIn(List<String> values) {
            addCriterion("phone_token in", values, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenNotIn(List<String> values) {
            addCriterion("phone_token not in", values, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenBetween(String value1, String value2) {
            addCriterion("phone_token between", value1, value2, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andPhoneTokenNotBetween(String value1, String value2) {
            addCriterion("phone_token not between", value1, value2, "phoneToken");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptIsNull() {
            addCriterion("building_number_encrypt is null");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptIsNotNull() {
            addCriterion("building_number_encrypt is not null");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptEqualTo(String value) {
            addCriterion("building_number_encrypt =", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptNotEqualTo(String value) {
            addCriterion("building_number_encrypt <>", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptGreaterThan(String value) {
            addCriterion("building_number_encrypt >", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptGreaterThanOrEqualTo(String value) {
            addCriterion("building_number_encrypt >=", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptLessThan(String value) {
            addCriterion("building_number_encrypt <", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptLessThanOrEqualTo(String value) {
            addCriterion("building_number_encrypt <=", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptLike(String value) {
            addCriterion("building_number_encrypt like", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptNotLike(String value) {
            addCriterion("building_number_encrypt not like", value, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptIn(List<String> values) {
            addCriterion("building_number_encrypt in", values, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptNotIn(List<String> values) {
            addCriterion("building_number_encrypt not in", values, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptBetween(String value1, String value2) {
            addCriterion("building_number_encrypt between", value1, value2, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andBuildingNumberEncryptNotBetween(String value1, String value2) {
            addCriterion("building_number_encrypt not between", value1, value2, "buildingNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptIsNull() {
            addCriterion("unit_number_encrypt is null");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptIsNotNull() {
            addCriterion("unit_number_encrypt is not null");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptEqualTo(String value) {
            addCriterion("unit_number_encrypt =", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptNotEqualTo(String value) {
            addCriterion("unit_number_encrypt <>", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptGreaterThan(String value) {
            addCriterion("unit_number_encrypt >", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptGreaterThanOrEqualTo(String value) {
            addCriterion("unit_number_encrypt >=", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptLessThan(String value) {
            addCriterion("unit_number_encrypt <", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptLessThanOrEqualTo(String value) {
            addCriterion("unit_number_encrypt <=", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptLike(String value) {
            addCriterion("unit_number_encrypt like", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptNotLike(String value) {
            addCriterion("unit_number_encrypt not like", value, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptIn(List<String> values) {
            addCriterion("unit_number_encrypt in", values, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptNotIn(List<String> values) {
            addCriterion("unit_number_encrypt not in", values, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptBetween(String value1, String value2) {
            addCriterion("unit_number_encrypt between", value1, value2, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andUnitNumberEncryptNotBetween(String value1, String value2) {
            addCriterion("unit_number_encrypt not between", value1, value2, "unitNumberEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptIsNull() {
            addCriterion("phone_encrypt is null");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptIsNotNull() {
            addCriterion("phone_encrypt is not null");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptEqualTo(String value) {
            addCriterion("phone_encrypt =", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptNotEqualTo(String value) {
            addCriterion("phone_encrypt <>", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptGreaterThan(String value) {
            addCriterion("phone_encrypt >", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptGreaterThanOrEqualTo(String value) {
            addCriterion("phone_encrypt >=", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptLessThan(String value) {
            addCriterion("phone_encrypt <", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptLessThanOrEqualTo(String value) {
            addCriterion("phone_encrypt <=", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptLike(String value) {
            addCriterion("phone_encrypt like", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptNotLike(String value) {
            addCriterion("phone_encrypt not like", value, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptIn(List<String> values) {
            addCriterion("phone_encrypt in", values, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptNotIn(List<String> values) {
            addCriterion("phone_encrypt not in", values, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptBetween(String value1, String value2) {
            addCriterion("phone_encrypt between", value1, value2, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andPhoneEncryptNotBetween(String value1, String value2) {
            addCriterion("phone_encrypt not between", value1, value2, "phoneEncrypt");
            return (Criteria) this;
        }

        public Criteria andStructTypeIsNull() {
            addCriterion("struct_type is null");
            return (Criteria) this;
        }

        public Criteria andStructTypeIsNotNull() {
            addCriterion("struct_type is not null");
            return (Criteria) this;
        }

        public Criteria andStructTypeEqualTo(Byte value) {
            addCriterion("struct_type =", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeNotEqualTo(Byte value) {
            addCriterion("struct_type <>", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeGreaterThan(Byte value) {
            addCriterion("struct_type >", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeGreaterThanOrEqualTo(Byte value) {
            addCriterion("struct_type >=", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeLessThan(Byte value) {
            addCriterion("struct_type <", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeLessThanOrEqualTo(Byte value) {
            addCriterion("struct_type <=", value, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeIn(List<Byte> values) {
            addCriterion("struct_type in", values, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeNotIn(List<Byte> values) {
            addCriterion("struct_type not in", values, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeBetween(Byte value1, Byte value2) {
            addCriterion("struct_type between", value1, value2, "structType");
            return (Criteria) this;
        }

        public Criteria andStructTypeNotBetween(Byte value1, Byte value2) {
            addCriterion("struct_type not between", value1, value2, "structType");
            return (Criteria) this;
        }

        public Criteria andAddressDetailIsNull() {
            addCriterion("address_detail is null");
            return (Criteria) this;
        }

        public Criteria andAddressDetailIsNotNull() {
            addCriterion("address_detail is not null");
            return (Criteria) this;
        }

        public Criteria andAddressDetailEqualTo(String value) {
            addCriterion("address_detail =", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailNotEqualTo(String value) {
            addCriterion("address_detail <>", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailGreaterThan(String value) {
            addCriterion("address_detail >", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailGreaterThanOrEqualTo(String value) {
            addCriterion("address_detail >=", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailLessThan(String value) {
            addCriterion("address_detail <", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailLessThanOrEqualTo(String value) {
            addCriterion("address_detail <=", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailLike(String value) {
            addCriterion("address_detail like", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailNotLike(String value) {
            addCriterion("address_detail not like", value, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailIn(List<String> values) {
            addCriterion("address_detail in", values, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailNotIn(List<String> values) {
            addCriterion("address_detail not in", values, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailBetween(String value1, String value2) {
            addCriterion("address_detail between", value1, value2, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressDetailNotBetween(String value1, String value2) {
            addCriterion("address_detail not between", value1, value2, "addressDetail");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptIsNull() {
            addCriterion("address_location_encrypt is null");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptIsNotNull() {
            addCriterion("address_location_encrypt is not null");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptEqualTo(String value) {
            addCriterion("address_location_encrypt =", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptNotEqualTo(String value) {
            addCriterion("address_location_encrypt <>", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptGreaterThan(String value) {
            addCriterion("address_location_encrypt >", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptGreaterThanOrEqualTo(String value) {
            addCriterion("address_location_encrypt >=", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptLessThan(String value) {
            addCriterion("address_location_encrypt <", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptLessThanOrEqualTo(String value) {
            addCriterion("address_location_encrypt <=", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptLike(String value) {
            addCriterion("address_location_encrypt like", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptNotLike(String value) {
            addCriterion("address_location_encrypt not like", value, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptIn(List<String> values) {
            addCriterion("address_location_encrypt in", values, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptNotIn(List<String> values) {
            addCriterion("address_location_encrypt not in", values, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptBetween(String value1, String value2) {
            addCriterion("address_location_encrypt between", value1, value2, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressLocationEncryptNotBetween(String value1, String value2) {
            addCriterion("address_location_encrypt not between", value1, value2, "addressLocationEncrypt");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeIsNull() {
            addCriterion("address_snapshot_code is null");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeIsNotNull() {
            addCriterion("address_snapshot_code is not null");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeEqualTo(String value) {
            addCriterion("address_snapshot_code =", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeNotEqualTo(String value) {
            addCriterion("address_snapshot_code <>", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeGreaterThan(String value) {
            addCriterion("address_snapshot_code >", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeGreaterThanOrEqualTo(String value) {
            addCriterion("address_snapshot_code >=", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeLessThan(String value) {
            addCriterion("address_snapshot_code <", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeLessThanOrEqualTo(String value) {
            addCriterion("address_snapshot_code <=", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeLike(String value) {
            addCriterion("address_snapshot_code like", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeNotLike(String value) {
            addCriterion("address_snapshot_code not like", value, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeIn(List<String> values) {
            addCriterion("address_snapshot_code in", values, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeNotIn(List<String> values) {
            addCriterion("address_snapshot_code not in", values, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeBetween(String value1, String value2) {
            addCriterion("address_snapshot_code between", value1, value2, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andAddressSnapshotCodeNotBetween(String value1, String value2) {
            addCriterion("address_snapshot_code not between", value1, value2, "addressSnapshotCode");
            return (Criteria) this;
        }

        public Criteria andBizLineIsNull() {
            addCriterion("biz_line is null");
            return (Criteria) this;
        }

        public Criteria andBizLineIsNotNull() {
            addCriterion("biz_line is not null");
            return (Criteria) this;
        }

        public Criteria andBizLineEqualTo(String value) {
            addCriterion("biz_line =", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineNotEqualTo(String value) {
            addCriterion("biz_line <>", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineGreaterThan(String value) {
            addCriterion("biz_line >", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineGreaterThanOrEqualTo(String value) {
            addCriterion("biz_line >=", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineLessThan(String value) {
            addCriterion("biz_line <", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineLessThanOrEqualTo(String value) {
            addCriterion("biz_line <=", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineLike(String value) {
            addCriterion("biz_line like", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineNotLike(String value) {
            addCriterion("biz_line not like", value, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineIn(List<String> values) {
            addCriterion("biz_line in", values, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineNotIn(List<String> values) {
            addCriterion("biz_line not in", values, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineBetween(String value1, String value2) {
            addCriterion("biz_line between", value1, value2, "bizLine");
            return (Criteria) this;
        }

        public Criteria andBizLineNotBetween(String value1, String value2) {
            addCriterion("biz_line not between", value1, value2, "bizLine");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeIsNull() {
            addCriterion("customer_type is null");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeIsNotNull() {
            addCriterion("customer_type is not null");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeEqualTo(Integer value) {
            addCriterion("customer_type =", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeNotEqualTo(Integer value) {
            addCriterion("customer_type <>", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeGreaterThan(Integer value) {
            addCriterion("customer_type >", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeGreaterThanOrEqualTo(Integer value) {
            addCriterion("customer_type >=", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeLessThan(Integer value) {
            addCriterion("customer_type <", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeLessThanOrEqualTo(Integer value) {
            addCriterion("customer_type <=", value, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeIn(List<Integer> values) {
            addCriterion("customer_type in", values, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeNotIn(List<Integer> values) {
            addCriterion("customer_type not in", values, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeBetween(Integer value1, Integer value2) {
            addCriterion("customer_type between", value1, value2, "customerType");
            return (Criteria) this;
        }

        public Criteria andCustomerTypeNotBetween(Integer value1, Integer value2) {
            addCriterion("customer_type not between", value1, value2, "customerType");
            return (Criteria) this;
        }

        // region 字段相关条件方法
        public Criteria andRegionIsNull() {
            addCriterion("region is null");
            return (Criteria) this;
        }

        public Criteria andRegionIsNotNull() {
            addCriterion("region is not null");
            return (Criteria) this;
        }

        public Criteria andRegionEqualTo(String value) {
            addCriterion("region =", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionNotEqualTo(String value) {
            addCriterion("region <>", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionGreaterThan(String value) {
            addCriterion("region >", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionGreaterThanOrEqualTo(String value) {
            addCriterion("region >=", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionLessThan(String value) {
            addCriterion("region <", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionLessThanOrEqualTo(String value) {
            addCriterion("region <=", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionLike(String value) {
            addCriterion("region like", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionNotLike(String value) {
            addCriterion("region not like", value, "region");
            return (Criteria) this;
        }

        public Criteria andRegionIn(List<String> values) {
            addCriterion("region in", values, "region");
            return (Criteria) this;
        }

        public Criteria andRegionNotIn(List<String> values) {
            addCriterion("region not in", values, "region");
            return (Criteria) this;
        }

        public Criteria andRegionBetween(String value1, String value2) {
            addCriterion("region between", value1, value2, "region");
            return (Criteria) this;
        }

        public Criteria andRegionNotBetween(String value1, String value2) {
            addCriterion("region not between", value1, value2, "region");
            return (Criteria) this;
        }

        // detailsV2Encrypt 字段相关条件方法
        public Criteria andDetailsV2EncryptIsNull() {
            addCriterion("details_v2_encrypt is null");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptIsNotNull() {
            addCriterion("details_v2_encrypt is not null");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptEqualTo(String value) {
            addCriterion("details_v2_encrypt =", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptNotEqualTo(String value) {
            addCriterion("details_v2_encrypt <>", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptGreaterThan(String value) {
            addCriterion("details_v2_encrypt >", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptGreaterThanOrEqualTo(String value) {
            addCriterion("details_v2_encrypt >=", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptLessThan(String value) {
            addCriterion("details_v2_encrypt <", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptLessThanOrEqualTo(String value) {
            addCriterion("details_v2_encrypt <=", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptLike(String value) {
            addCriterion("details_v2_encrypt like", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptNotLike(String value) {
            addCriterion("details_v2_encrypt not like", value, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptIn(List<String> values) {
            addCriterion("details_v2_encrypt in", values, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptNotIn(List<String> values) {
            addCriterion("details_v2_encrypt not in", values, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptBetween(String value1, String value2) {
            addCriterion("details_v2_encrypt between", value1, value2, "detailsV2Encrypt");
            return (Criteria) this;
        }

        public Criteria andDetailsV2EncryptNotBetween(String value1, String value2) {
            addCriterion("details_v2_encrypt not between", value1, value2, "detailsV2Encrypt");
            return (Criteria) this;
        }

    }

    public static class Criteria extends GeneratedCriteria {
        protected Criteria() {
            super();
        }
    }

    public static class Criterion {
        private String condition;

        private Object value;

        private Object secondValue;

        private boolean noValue;

        private boolean singleValue;

        private boolean betweenValue;

        private boolean listValue;

        private String typeHandler;

        public String getCondition() {
            return condition;
        }

        public Object getValue() {
            return value;
        }

        public Object getSecondValue() {
            return secondValue;
        }

        public boolean isNoValue() {
            return noValue;
        }

        public boolean isSingleValue() {
            return singleValue;
        }

        public boolean isBetweenValue() {
            return betweenValue;
        }

        public boolean isListValue() {
            return listValue;
        }

        public String getTypeHandler() {
            return typeHandler;
        }

        protected Criterion(String condition) {
            super();
            this.condition = condition;
            this.typeHandler = null;
            this.noValue = true;
        }

        protected Criterion(String condition, Object value, String typeHandler) {
            super();
            this.condition = condition;
            this.value = value;
            this.typeHandler = typeHandler;
            if (value instanceof List<?>) {
                this.listValue = true;
            } else {
                this.singleValue = true;
            }
        }

        protected Criterion(String condition, Object value) {
            this(condition, value, null);
        }

        protected Criterion(String condition, Object value, Object secondValue, String typeHandler) {
            super();
            this.condition = condition;
            this.value = value;
            this.secondValue = secondValue;
            this.typeHandler = typeHandler;
            this.betweenValue = true;
        }

        protected Criterion(String condition, Object value, Object secondValue) {
            this(condition, value, secondValue, null);
        }
    }
}