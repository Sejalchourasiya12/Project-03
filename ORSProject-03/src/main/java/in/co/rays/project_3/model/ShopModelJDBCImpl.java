package in.co.rays.project_3.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import org.apache.log4j.Logger;

import in.co.rays.project_3.dto.ShopDTO;
import in.co.rays.project_3.exception.ApplicationException;
import in.co.rays.project_3.exception.DatabaseException;
import in.co.rays.project_3.exception.DuplicateRecordException;
import in.co.rays.project_3.util.JDBCDataSource;

/**
 * JDBC implementation of Shop model
 *  @author Sejal Chourasiya
 *
 */
public class ShopModelJDBCImpl implements ShopModelInt {

	private static Logger log = Logger.getLogger(ShopModelJDBCImpl.class);
	Connection con = null;
	PreparedStatement ps = null;

	/**
	 * create id
	 * 
	 * @return pk
	 * @throws DatabaseException
	 */
	public long nextPK() throws DatabaseException {
		long pk = 0;
		log.debug("model nextPk start");

		try {
			con = JDBCDataSource.getConnection();
			ps = con.prepareStatement("select max(ID) from st_shop");
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				pk = rs.getLong(1);
			}
			ps.close();
			con.close();
		} catch (Exception e) {
			log.error("Database Exception", e);
			throw new DatabaseException("Exception getting in pk");
		} finally {
			JDBCDataSource.closeConnection(con);
		}
		log.debug("model nextpk end");
		return pk + 1;

	}

	/**
	 * add new shop
	 * 
	 * @param dto
	 * @return pk
	 * @throws ApplicationException
	 * @throws DuplicateRecordException
	 */
	@Override
	public long add(ShopDTO dto) throws ApplicationException, DuplicateRecordException {
		long pk = 0;
		log.debug("model add start");

		ShopDTO duplicate = findByShopName(dto.getShopName());
		if (duplicate != null) {
			throw new DuplicateRecordException("Shop Name already exists");
		}

		String query = "insert into st_shop values(?,?,?,?,?,?,?,?,?)";
		try {
			pk = nextPK();
			con = JDBCDataSource.getConnection();
			con.setAutoCommit(false);
			PreparedStatement ps = con.prepareStatement(query);
			ps.setLong(1, pk);
			ps.setString(2, dto.getShopName());
			ps.setString(3, dto.getOwnerName());
			ps.setString(4, dto.getAddress());
			ps.setString(5, dto.getContactNo());

			ps.setString(6, dto.getCreatedBy());
			ps.setString(7, dto.getModifiedBy());
			ps.setTimestamp(8, dto.getCreatedDatetime());
			ps.setTimestamp(9, dto.getModifiedDatetime());

			int a = ps.executeUpdate();
			System.out.println("ok:");
			ps.close();
			con.commit();
			dto.setId(pk);
		} catch (Exception e) {
			log.error("Database Exception..", e);
			try {
				con.rollback();
			} catch (Exception ex) {
				throw new ApplicationException("Exception : add rollback exception " + ex.getMessage());
			}
			throw new ApplicationException("Exception : Exception in add Shop");
		} finally {
			JDBCDataSource.closeConnection(con);
		}
		log.debug("Model add End");
		return pk;
	}

	/**
	 * update shop information
	 * 
	 * @param dto
	 * @throws ApplicationException
	 * @throws DuplicateRecordException
	 */
	@Override
	public void update(ShopDTO dto) throws ApplicationException, DuplicateRecordException {

		ShopDTO duplicate = findByShopName(dto.getShopName());
		if (duplicate != null && duplicate.getId() != dto.getId()) {
			throw new DuplicateRecordException("Shop Name already exists");
		}

		Connection con = null;
		PreparedStatement ps = null;

		try {
			con = JDBCDataSource.getConnection();
			ps = con.prepareStatement("UPDATE st_shop SET SHOP_NAME=?,OWNER_NAME=?,ADDRESS=?,CONTACT_NO=?"
					+ ",CREATED_BY=?,MODIFIED_BY=?,CREATED_DATETIME=?," + "MODIFIED_DATETIME=? WHERE ID=?");
			con.setAutoCommit(false);

			ps.setString(1, dto.getShopName());
			ps.setString(2, dto.getOwnerName());
			ps.setString(3, dto.getAddress());
			ps.setString(4, dto.getContactNo());
			ps.setString(5, dto.getCreatedBy());
			ps.setString(6, dto.getModifiedBy());
			ps.setTimestamp(7, dto.getCreatedDatetime());
			ps.setTimestamp(8, dto.getModifiedDatetime());
			ps.setLong(9, dto.getId());
			ps.executeUpdate();
			System.out.println("DATA UPDATE ");
			ps.close();
			con.commit();
		} catch (Exception e) {
			throw new ApplicationException("exception in shop model update...." + e.getMessage());
		}
		JDBCDataSource.closeConnection(con);

	}

	/**
	 * delete shop information in table
	 * 
	 * @param dto
	 * @throws ApplicationException
	 */
	@Override
	public void delete(ShopDTO dto) throws ApplicationException {
		log.debug("model delete start");
		String query = " delete  from st_shop where ID=?";
		try {
			con = JDBCDataSource.getConnection();
			con.setAutoCommit(false);
			ps = con.prepareStatement(query);
			ps.setLong(1, dto.getId());
			int a = ps.executeUpdate();

			System.out.print("ok " + a);
			ps.close();
			con.commit();
		} catch (Exception e) {
			log.error("Database Exception..", e);
			try {
				con.rollback();
			} catch (Exception ex) {
				throw new ApplicationException("Exception : Delete rollback exception " + ex.getMessage());
			}
			throw new ApplicationException("Exception : Exception in delete shop");
		} finally {
			JDBCDataSource.closeConnection(con);
		}
		log.debug("Model delete Started");
	}

	@Override
	public List list() throws ApplicationException {
		return list(0, 0);
	}

	/**
	 * to show shop list
	 * 
	 * @param pageNo
	 * @param pageSize
	 * @return list
	 * @throws ApplicationException
	 */
	@Override
	public List list(int pageNo, int pageSize) throws ApplicationException {
		log.debug("Model list Started");
		ArrayList list = new ArrayList();
		StringBuffer sql = new StringBuffer("select * from st_shop");
		if (pageSize > 0) {
			pageNo = (pageNo - 1) * pageSize;
			sql.append(" limit " + pageNo + "," + pageSize);
		}

		Connection conn = null;
		ShopDTO dto = null;
		try {
			conn = JDBCDataSource.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql.toString());
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				dto = new ShopDTO();
				dto.setId(rs.getLong(1));
				dto.setShopName(rs.getString(2));
				dto.setOwnerName(rs.getString(3));
				dto.setAddress(rs.getString(4));
				dto.setContactNo(rs.getString(5));
				dto.setCreatedBy(rs.getString(6));
				dto.setModifiedBy(rs.getString(7));
				dto.setCreatedDatetime(rs.getTimestamp(8));
				dto.setModifiedDatetime(rs.getTimestamp(9));

				list.add(dto);
			}
			rs.close();
		} catch (Exception e) {
			log.error("Database Exception..", e);
			throw new ApplicationException("Exception : Exception in getting list of Shop");
		} finally {
			JDBCDataSource.closeConnection(conn);
		}

		log.debug("Model list End");
		return list;

	}

	@Override
	public List search(ShopDTO dto) throws ApplicationException {
		return search(dto, 0, 0);
	}

	/**
	 * search list of shop detail
	 * 
	 * @param sdto1
	 * @param pageNo
	 * @param pageSize
	 * @return list
	 * @throws ApplicationException
	 */
	@Override
	public List search(ShopDTO sdto1, int pageNo, int pageSize) throws ApplicationException {
		log.debug("model search start");
		StringBuffer sql = new StringBuffer("select * from st_shop where 1=1");
		if (sdto1 != null) {

			if (sdto1.getId() > 0) {
				sql.append(" AND ID = " + sdto1.getId());
			}
			if ((sdto1.getShopName() != null) && (sdto1.getShopName().length() > 0)) {
				sql.append(" AND SHOP_NAME like '" + sdto1.getShopName() + "%'");
			}
			if ((sdto1.getOwnerName() != null) && (sdto1.getOwnerName().length() > 0)) {
				sql.append(" AND OWNER_NAME like '" + sdto1.getOwnerName() + "%'");
			}
			if ((sdto1.getAddress() != null) && (sdto1.getAddress().length() > 0)) {
				sql.append(" AND ADDRESS like '" + sdto1.getAddress() + "%'");
			}
			if ((sdto1.getContactNo() != null) && (sdto1.getContactNo().length() > 0)) {
				sql.append(" AND CONTACT_NO like '" + sdto1.getContactNo() + "%'");
			}
		}
		if (pageSize > 0) {
			pageNo = (pageNo - 1) * pageSize;
			sql.append(" Limit " + pageNo + "," + pageSize);
		}

		ArrayList<ShopDTO> ar = new ArrayList<ShopDTO>();
		Connection con = null;
		try {

			con = JDBCDataSource.getConnection();

			PreparedStatement ps = con.prepareStatement(sql.toString());

			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ShopDTO dto = new ShopDTO();
				dto.setId(rs.getLong(1));
				dto.setShopName(rs.getString(2));
				dto.setOwnerName(rs.getString(3));
				dto.setAddress(rs.getString(4));
				dto.setContactNo(rs.getString(5));
				dto.setCreatedBy(rs.getString(6));
				dto.setModifiedBy(rs.getString(7));
				dto.setCreatedDatetime(rs.getTimestamp(8));
				dto.setModifiedDatetime(rs.getTimestamp(9));
				ar.add(dto);
			}

		} catch (Exception e) {
			log.error("Database Exception..", e);
			throw new ApplicationException("Exception : Exception in search shop");
		} finally {
			JDBCDataSource.closeConnection(con);
		}

		log.debug("Model search End");

		return ar;

	}

	/**
	 * find information by pk
	 * 
	 * @param pk
	 * @return dto
	 * @throws ApplicationException
	 */
	@Override
	public ShopDTO findByPK(long pk) throws ApplicationException {
		log.debug("model findby pk start");
		ShopDTO dto = null;
		try {
			Connection con = JDBCDataSource.getConnection();
			PreparedStatement ps = con.prepareStatement("select * from st_shop where ID=?");
			ps.setLong(1, pk);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				dto = new ShopDTO();
				dto.setId(rs.getLong(1));
				dto.setShopName(rs.getString(2));
				dto.setOwnerName(rs.getString(3));
				dto.setAddress(rs.getString(4));
				dto.setContactNo(rs.getString(5));
				dto.setCreatedBy(rs.getString(6));
				dto.setModifiedBy(rs.getString(7));
				dto.setCreatedDatetime(rs.getTimestamp(8));
				dto.setModifiedDatetime(rs.getTimestamp(9));
			}
			ps.close();

		} catch (Exception e) {
			log.error("Database Exception..", e);
			throw new ApplicationException("Exception : Exception in getting shop by pk");
		} finally {
			JDBCDataSource.closeConnection(con);
		}
		log.debug("model findBy pk end");

		return dto;

	}

	/**
	 * find shop by shop name
	 * 
	 * @param shopName
	 * @return dto
	 * @throws ApplicationException
	 */
	@Override
	public ShopDTO findByShopName(String shopName) throws ApplicationException {
		StringBuffer sql = new StringBuffer("SELECT * FROM st_shop WHERE SHOP_NAME=?");
		ShopDTO dto = null;
		Connection conn = null;

		try {
			conn = JDBCDataSource.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql.toString());
			pstmt.setString(1, shopName);
			ResultSet rs = pstmt.executeQuery();

			while (rs.next()) {
				dto = new ShopDTO();
				dto.setId(rs.getLong(1));
				dto.setShopName(rs.getString(2));
				dto.setOwnerName(rs.getString(3));
				dto.setAddress(rs.getString(4));
				dto.setContactNo(rs.getString(5));
				dto.setCreatedBy(rs.getString(6));
				dto.setModifiedBy(rs.getString(7));
				dto.setCreatedDatetime(rs.getTimestamp(8));
				dto.setModifiedDatetime(rs.getTimestamp(9));
			}
			pstmt.close();
			rs.close();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			JDBCDataSource.closeConnection(conn);
		}
		return dto;
	}

}